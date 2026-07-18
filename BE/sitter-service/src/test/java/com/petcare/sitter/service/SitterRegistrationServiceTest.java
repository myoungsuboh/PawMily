package com.petcare.sitter.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.petcare.common.error.BusinessException;
import com.petcare.common.error.ErrorCode;
import com.petcare.sitter.dao.SitterRegistrationDao;
import com.petcare.sitter.domain.Sitter;
import com.petcare.sitter.domain.SitterStatus;
import com.petcare.sitter.dto.SitterStatusResponse;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;

/**
 * SitterRegistrationService 단위 테스트.
 *
 * <p>skills/backEnd/testing-junit-mockito.md 규칙 2 (Mockito given/when/then)
 *
 * <p>검증 대상: 409 ALREADY_REGISTERED, 심사 상태기계(충돌 P: PENDING→APPROVED|REJECTED 만),
 * 404 SITTER_NOT_FOUND.
 */
@ExtendWith(MockitoExtension.class)
class SitterRegistrationServiceTest {

    @Mock private SitterRegistrationDao dao;
    @InjectMocks private SitterRegistrationService service;

    private static final UUID USER = UUID.randomUUID();

    private Sitter pendingSitter() {
        return Sitter.builder()
                .userId(USER).name("김시터").experience("2년").location("서울")
                .status(SitterStatus.PENDING).build();
    }

    @Nested
    @DisplayName("등록 신청")
    class Register {

        @Test
        @DisplayName("신규 사용자면 PENDING 시터를 만들고 자식 종류를 저장한다")
        void registers() {
            given(dao.existsByUserId(USER)).willReturn(false);

            SitterStatusResponse res = service.register(pendingSitter(), List.of("강아지", "고양이"));

            assertThat(res.status()).isEqualTo(SitterStatus.PENDING);
            assertThat(res.sitterId()).isNotNull();
            verify(dao).insertSitter(any());
            verify(dao).insertPetTypes(eq(res.sitterId()), eq(List.of("강아지", "고양이")));
        }

        @Test
        @DisplayName("중복 종류를 보내면 합쳐서 저장한다 (자식 유니크 위반 방지)")
        void dedupesPetTypes() {
            given(dao.existsByUserId(USER)).willReturn(false);

            SitterStatusResponse res =
                    service.register(pendingSitter(), List.of("강아지", "강아지", "고양이"));

            // 중복 '강아지' 는 한 번만 저장되어야 한다
            verify(dao).insertPetTypes(eq(res.sitterId()), eq(List.of("강아지", "고양이")));
        }

        @Test
        @DisplayName("이미 등록/심사 중이면 409 ALREADY_REGISTERED")
        void rejectsDuplicate() {
            given(dao.existsByUserId(USER)).willReturn(true);

            assertThatThrownBy(() -> service.register(pendingSitter(), List.of("강아지")))
                    .isInstanceOf(BusinessException.class)
                    .satisfies(e -> assertThat(((BusinessException) e).errorCode())
                            .isEqualTo(ErrorCode.ALREADY_REGISTERED));

            verify(dao, never()).insertSitter(any());
        }

        @Test
        @DisplayName("사전 조회 통과 후 DB 유니크 경합이면 409 로 변환한다")
        void mapsRaceToDuplicate() {
            given(dao.existsByUserId(USER)).willReturn(false);
            willThrow(new DuplicateKeyException("ux_sitters_user")).given(dao).insertSitter(any());

            assertThatThrownBy(() -> service.register(pendingSitter(), List.of("강아지")))
                    .isInstanceOf(BusinessException.class)
                    .satisfies(e -> assertThat(((BusinessException) e).errorCode())
                            .isEqualTo(ErrorCode.ALREADY_REGISTERED));

            verify(dao, never()).insertPetTypes(any(), any());
        }
    }

    @Nested
    @DisplayName("심사 상태 변경")
    class ChangeStatus {

        private Sitter sitterWith(SitterStatus status) {
            UUID id = UUID.randomUUID();
            return Sitter.builder().id(id).status(status).build();
        }

        private static final UUID ADMIN = UUID.randomUUID();

        @Test
        @DisplayName("PENDING → APPROVED 승인 (심사자 id 를 updated_by 로 전달)")
        void approves() {
            Sitter s = sitterWith(SitterStatus.PENDING);
            given(dao.findStatusById(s.getId())).willReturn(Optional.of(s));
            given(dao.updateStatus(eq(s.getId()), eq("APPROVED"), eq(ADMIN))).willReturn(1);

            SitterStatusResponse res = service.changeStatus(s.getId(), SitterStatus.APPROVED, ADMIN);

            assertThat(res.status()).isEqualTo(SitterStatus.APPROVED);
            // 감사: 심사한 admin 을 updated_by 로 기록한다
            verify(dao).updateStatus(eq(s.getId()), eq("APPROVED"), eq(ADMIN));
        }

        @Test
        @DisplayName("PENDING → REJECTED 거절")
        void rejects() {
            Sitter s = sitterWith(SitterStatus.PENDING);
            given(dao.findStatusById(s.getId())).willReturn(Optional.of(s));
            given(dao.updateStatus(eq(s.getId()), eq("REJECTED"), eq(ADMIN))).willReturn(1);

            SitterStatusResponse res = service.changeStatus(s.getId(), SitterStatus.REJECTED, ADMIN);

            assertThat(res.status()).isEqualTo(SitterStatus.REJECTED);
        }

        @Test
        @DisplayName("이미 APPROVED 인 시터의 재전이는 400 INVALID_STATUS_TRANSITION")
        void rejectsTransitionFromApproved() {
            Sitter s = sitterWith(SitterStatus.APPROVED);
            given(dao.findStatusById(s.getId())).willReturn(Optional.of(s));

            assertThatThrownBy(() -> service.changeStatus(s.getId(), SitterStatus.REJECTED, ADMIN))
                    .isInstanceOf(BusinessException.class)
                    .satisfies(e -> assertThat(((BusinessException) e).errorCode())
                            .isEqualTo(ErrorCode.INVALID_STATUS_TRANSITION));

            verify(dao, never()).updateStatus(any(), any(), any());
        }

        @Test
        @DisplayName("이미 REJECTED 인 시터의 재전이도 400")
        void rejectsTransitionFromRejected() {
            Sitter s = sitterWith(SitterStatus.REJECTED);
            given(dao.findStatusById(s.getId())).willReturn(Optional.of(s));

            assertThatThrownBy(() -> service.changeStatus(s.getId(), SitterStatus.APPROVED, ADMIN))
                    .isInstanceOf(BusinessException.class)
                    .satisfies(e -> assertThat(((BusinessException) e).errorCode())
                            .isEqualTo(ErrorCode.INVALID_STATUS_TRANSITION));
        }

        @Test
        @DisplayName("경합 방어: find 시 PENDING 이었으나 CAS UPDATE 가 0행이면 400 (동시 결정)")
        void rejectsLostUpdateRace() {
            // 다른 admin 이 그 사이 먼저 결정 → WHERE status='PENDING' 이 0행을 갱신
            Sitter s = sitterWith(SitterStatus.PENDING);
            given(dao.findStatusById(s.getId())).willReturn(Optional.of(s));
            given(dao.updateStatus(eq(s.getId()), eq("APPROVED"), eq(ADMIN))).willReturn(0);

            assertThatThrownBy(() -> service.changeStatus(s.getId(), SitterStatus.APPROVED, ADMIN))
                    .isInstanceOf(BusinessException.class)
                    .satisfies(e -> assertThat(((BusinessException) e).errorCode())
                            .isEqualTo(ErrorCode.INVALID_STATUS_TRANSITION));
        }

        @Test
        @DisplayName("없는 시터면 404 SITTER_NOT_FOUND")
        void rejectsMissing() {
            UUID id = UUID.randomUUID();
            given(dao.findStatusById(id)).willReturn(Optional.empty());

            assertThatThrownBy(() -> service.changeStatus(id, SitterStatus.APPROVED, ADMIN))
                    .isInstanceOf(BusinessException.class)
                    .satisfies(e -> assertThat(((BusinessException) e).errorCode())
                            .isEqualTo(ErrorCode.SITTER_NOT_FOUND));
        }
    }
}
