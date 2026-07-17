package com.petcare.pet.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.petcare.common.error.BusinessException;
import com.petcare.common.error.ErrorCode;
import com.petcare.pet.dao.PetDao;
import com.petcare.pet.domain.Pet;
import com.petcare.pet.domain.PetGender;
import java.time.LocalDate;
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
 * PetService 단위 테스트.
 *
 * <p>skills/backEnd/testing-junit-mockito.md 규칙 2 (Mockito given/when/then)
 *
 * <p>검증 대상 정책:
 * POL-07 (동일 계정 내 이름+종 중복 방지) · 소유권 검사 (Pet.ownerId == requester.userId)
 */
@ExtendWith(MockitoExtension.class)
class PetServiceTest {

    @Mock private PetDao petDao;
    @InjectMocks private PetService petService;

    private static final UUID OWNER = UUID.randomUUID();

    private Pet newPet(String name, String species) {
        return Pet.builder()
                .ownerId(OWNER)
                .name(name)
                .species(species)
                .birthDate(LocalDate.of(2022, 1, 1))
                .gender(PetGender.MALE)
                .neutered(true)
                .build();
    }

    @Nested
    @DisplayName("펫 등록")
    class Register {

        @Test
        @DisplayName("정상 등록되면 id 가 부여되고 insert 된다")
        void registers() {
            Pet pet = newPet("멍멍이", "강아지");
            given(petDao.existsByOwnerAndNameAndSpecies(eq(OWNER), eq("멍멍이"), eq("강아지"), isNull()))
                    .willReturn(false);

            Pet saved = petService.register(pet);

            assertThat(saved.getId()).isNotNull();
            verify(petDao).insert(pet);
        }

        @Test
        @DisplayName("POL-07: 같은 계정에 이름+종이 같은 펫이 있으면 409 DUPLICATE_PET")
        void rejectsDuplicate() {
            Pet pet = newPet("멍멍이", "강아지");
            given(petDao.existsByOwnerAndNameAndSpecies(eq(OWNER), eq("멍멍이"), eq("강아지"), isNull()))
                    .willReturn(true);

            assertThatThrownBy(() -> petService.register(pet))
                    .isInstanceOf(BusinessException.class)
                    .satisfies(e -> assertThat(((BusinessException) e).errorCode())
                            .isEqualTo(ErrorCode.DUPLICATE_PET));

            verify(petDao, never()).insert(any());
        }

        @Test
        @DisplayName("POL-07: 사전 조회를 통과해도 DB 유니크 제약에 걸리면 409 로 변환한다 (동시 등록 경합)")
        void mapsDbUniqueViolationToDuplicate() {
            Pet pet = newPet("멍멍이", "강아지");
            given(petDao.existsByOwnerAndNameAndSpecies(any(), any(), any(), isNull())).willReturn(false);
            // 사전 조회와 INSERT 사이에 다른 요청이 끼어든 상황
            willThrow(new DuplicateKeyException("ux_pets_owner_name_species")).given(petDao).insert(any());

            assertThatThrownBy(() -> petService.register(pet))
                    .isInstanceOf(BusinessException.class)
                    .satisfies(e -> assertThat(((BusinessException) e).errorCode())
                            .isEqualTo(ErrorCode.DUPLICATE_PET));
        }

        @Test
        @DisplayName("이름이 같아도 종이 다르면 등록된다 (POL-07 은 이름+종 '완전 일치'만 막는다)")
        void allowsSameNameDifferentSpecies() {
            Pet pet = newPet("보리", "고양이");
            given(petDao.existsByOwnerAndNameAndSpecies(eq(OWNER), eq("보리"), eq("고양이"), isNull()))
                    .willReturn(false);

            Pet saved = petService.register(pet);

            assertThat(saved.getId()).isNotNull();
            verify(petDao).insert(pet);
        }
    }

    @Nested
    @DisplayName("펫 수정")
    class Update {

        @Test
        @DisplayName("본인 펫이면 수정된다")
        void updatesOwnPet() {
            UUID petId = UUID.randomUUID();
            Pet existing = newPet("멍멍이", "강아지");
            existing.setId(petId);
            Pet changes = Pet.builder().personality("차분함").build();

            given(petDao.findById(petId)).willReturn(Optional.of(existing));
            given(petDao.update(changes)).willReturn(1);

            petService.update(petId, changes, OWNER);

            verify(petDao).update(changes);
            assertThat(changes.getUpdatedBy()).isEqualTo(OWNER);
        }

        @Test
        @DisplayName("타인 펫이면 403 FORBIDDEN_OWNER — 수정하지 않는다")
        void rejectsOtherUsersPet() {
            UUID petId = UUID.randomUUID();
            Pet existing = newPet("멍멍이", "강아지");
            existing.setId(petId);
            given(petDao.findById(petId)).willReturn(Optional.of(existing));

            UUID attacker = UUID.randomUUID();
            assertThatThrownBy(() -> petService.update(petId, Pet.builder().name("해킹").build(), attacker))
                    .isInstanceOf(BusinessException.class)
                    .satisfies(e -> assertThat(((BusinessException) e).errorCode())
                            .isEqualTo(ErrorCode.FORBIDDEN_OWNER));

            verify(petDao, never()).update(any());
        }

        @Test
        @DisplayName("없는 펫이면 404 PET_NOT_FOUND")
        void rejectsMissingPet() {
            UUID petId = UUID.randomUUID();
            given(petDao.findById(petId)).willReturn(Optional.empty());

            assertThatThrownBy(() -> petService.update(petId, Pet.builder().build(), OWNER))
                    .isInstanceOf(BusinessException.class)
                    .satisfies(e -> assertThat(((BusinessException) e).errorCode())
                            .isEqualTo(ErrorCode.PET_NOT_FOUND));
        }

        @Test
        @DisplayName("POL-07: 이름을 다른 펫과 겹치게 바꾸면 409 DUPLICATE_PET")
        void rejectsRenameIntoDuplicate() {
            UUID petId = UUID.randomUUID();
            Pet existing = newPet("멍멍이", "강아지");
            existing.setId(petId);
            given(petDao.findById(petId)).willReturn(Optional.of(existing));
            // 같은 보호자에게 이미 "보리/강아지" 가 있다 (자기 자신은 제외하고 검사)
            given(petDao.existsByOwnerAndNameAndSpecies(eq(OWNER), eq("보리"), eq("강아지"), eq(petId)))
                    .willReturn(true);

            assertThatThrownBy(() -> petService.update(petId, Pet.builder().name("보리").build(), OWNER))
                    .isInstanceOf(BusinessException.class)
                    .satisfies(e -> assertThat(((BusinessException) e).errorCode())
                            .isEqualTo(ErrorCode.DUPLICATE_PET));

            verify(petDao, never()).update(any());
        }

        @Test
        @DisplayName("이름/종을 그대로 두면 중복 검사를 하지 않는다 (자기 자신과 충돌 방지)")
        void skipsDuplicateCheckWhenIdentityUnchanged() {
            UUID petId = UUID.randomUUID();
            Pet existing = newPet("멍멍이", "강아지");
            existing.setId(petId);
            given(petDao.findById(petId)).willReturn(Optional.of(existing));
            given(petDao.update(any())).willReturn(1);

            // 성격만 바꾼다 — 이름/종 불변
            petService.update(petId, Pet.builder().personality("활발함").build(), OWNER);

            verify(petDao, never()).existsByOwnerAndNameAndSpecies(any(), any(), any(), any());
        }
    }
}
