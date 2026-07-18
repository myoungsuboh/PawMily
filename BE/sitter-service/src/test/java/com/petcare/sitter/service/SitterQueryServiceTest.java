package com.petcare.sitter.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import com.petcare.common.error.BusinessException;
import com.petcare.common.error.ErrorCode;
import com.petcare.sitter.dao.SitterProfileDao;
import com.petcare.sitter.dao.SitterSearchDao;
import com.petcare.sitter.domain.Review;
import com.petcare.sitter.domain.Sitter;
import com.petcare.sitter.domain.SitterStatus;
import com.petcare.sitter.domain.search.SitterSearchCriteria;
import com.petcare.sitter.domain.search.SitterSortBy;
import com.petcare.sitter.dto.SitterProfileResponse;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * SitterQueryService 단위 테스트.
 *
 * <p>skills/backEnd/testing-junit-mockito.md 규칙 2 (Mockito given/when/then)
 *
 * <p>검증 대상: 검색 파라미터 검증(validation-bean 규칙 1,2), petType enum→문자열 매핑(충돌 K),
 * 결과 상한(pagination-filtering 규칙 5), 프로필 조립 + 404.
 */
@ExtendWith(MockitoExtension.class)
class SitterQueryServiceTest {

    @Mock private SitterSearchDao searchDao;
    @Mock private SitterProfileDao profileDao;

    private SitterQueryService service() {
        return new SitterQueryService(searchDao, profileDao);
    }

    @Nested
    @DisplayName("검색 파라미터 검증")
    class Validation {

        @Test
        @DisplayName("region 누락 시 400 + '잘못된 검색 조건입니다'")
        void rejectsMissingRegion() {
            assertThatThrownBy(() -> service().search(null, "2026-08-01", "DOG", null, null, null))
                    .isInstanceOf(BusinessException.class)
                    .satisfies(e -> {
                        assertThat(((BusinessException) e).errorCode()).isEqualTo(ErrorCode.INVALID_INPUT);
                        assertThat(e.getMessage()).isEqualTo("잘못된 검색 조건입니다");
                    });
        }

        @Test
        @DisplayName("region 이 50자를 넘으면 거부")
        void rejectsTooLongRegion() {
            String longRegion = "가".repeat(51);
            assertThatThrownBy(() -> service().search(longRegion, "2026-08-01", "DOG", null, null, null))
                    .isInstanceOf(BusinessException.class);
        }

        @Test
        @DisplayName("date 형식 오류 시 거부")
        void rejectsBadDate() {
            assertThatThrownBy(() -> service().search("서울", "not-a-date", "DOG", null, null, null))
                    .isInstanceOf(BusinessException.class)
                    .satisfies(e -> assertThat(e.getMessage()).isEqualTo("잘못된 검색 조건입니다"));
        }

        @Test
        @DisplayName("petType 이 enum 밖이면 거부")
        void rejectsBadPetType() {
            assertThatThrownBy(() -> service().search("서울", "2026-08-01", "HAMSTER", null, null, null))
                    .isInstanceOf(BusinessException.class);
        }

        @Test
        @DisplayName("careType 이 enum 밖이면 거부")
        void rejectsBadCareType() {
            assertThatThrownBy(() -> service().search("서울", "2026-08-01", "DOG", "OVERNIGHT", null, null))
                    .isInstanceOf(BusinessException.class);
        }
    }

    @Nested
    @DisplayName("검색 조건 구성")
    class CriteriaBuilding {

        /** search() 호출 후 DAO 에 전달된 검색 조건을 캡처한다. */
        private SitterSearchCriteria capture() {
            ArgumentCaptor<SitterSearchCriteria> captor = ArgumentCaptor.forClass(SitterSearchCriteria.class);
            org.mockito.Mockito.verify(searchDao).search(captor.capture());
            return captor.getValue();
        }

        @Test
        @DisplayName("충돌 K: petType=DOG 은 인정 문자열 집합(dog/강아지/개)으로 변환된다")
        void mapsPetTypeToAcceptedValues() {
            given(searchDao.search(any())).willReturn(List.of());
            service().search("서울", "2026-08-01", "dog", null, null, null);
            assertThat(capture().petTypeValues()).contains("dog", "강아지", "개");
        }

        @Test
        @DisplayName("sortBy 기본값은 REVIEW_COUNT")
        void defaultsToReviewCount() {
            given(searchDao.search(any())).willReturn(List.of());
            service().search("서울", "2026-08-01", "CAT", null, null, null);
            assertThat(capture().sortBy()).isEqualTo(SitterSortBy.REVIEW_COUNT);
        }

        @Test
        @DisplayName("careType=VISITING 은 '방문' 키워드로 변환된다")
        void mapsCareTypeKeyword() {
            given(searchDao.search(any())).willReturn(List.of());
            service().search("서울", "2026-08-01", "DOG", "VISITING", null, null);
            assertThat(capture().careTypeKeywords()).containsExactly("방문");
        }

        @Test
        @DisplayName("충돌 M: careType=BOARDING 은 '위탁'과 '보딩' 두 키워드로 매치된다")
        void mapsBoardingToMultipleKeywords() {
            given(searchDao.search(any())).willReturn(List.of());
            service().search("서울", "2026-08-01", "DOG", "BOARDING", null, null);
            assertThat(capture().careTypeKeywords()).containsExactlyInAnyOrder("위탁", "보딩");
        }

        @Test
        @DisplayName("소문자 careType(visiting)도 파싱된다 — Locale.ROOT 로 대문자화")
        void parsesLowercaseCareType() {
            given(searchDao.search(any())).willReturn(List.of());
            service().search("서울", "2026-08-01", "DOG", "visiting", null, null);
            assertThat(capture().careTypeKeywords()).containsExactly("방문");
        }

        @Test
        @DisplayName("region 의 LIKE 특수문자(% _ \\)는 이스케이프되어 전달된다")
        void escapesLikeWildcardsInRegion() {
            given(searchDao.search(any())).willReturn(List.of());
            service().search("강남%_구", "2026-08-01", "DOG", null, null, null);
            // % _ 가 각각 \% \_ 로 이스케이프되어야 와일드카드가 아닌 리터럴로 매치된다
            assertThat(capture().region()).isEqualTo("강남\\%\\_구");
        }

        @Test
        @DisplayName("filter 의 공백 항목은 제거된다")
        void cleansBlankFilters() {
            given(searchDao.search(any())).willReturn(List.of());
            service().search("서울", "2026-08-01", "DOG", null, null, List.of("대형견 가능", "  ", ""));
            assertThat(capture().filters()).containsExactly("대형견 가능");
        }

        @Test
        @DisplayName("규칙 5: 결과 상한(50)이 조건에 설정된다")
        void appliesResultLimit() {
            given(searchDao.search(any())).willReturn(List.of());
            service().search("서울", "2026-08-01", "DOG", null, null, null);
            assertThat(capture().limit()).isEqualTo(SitterQueryService.MAX_SEARCH_RESULTS);
        }
    }

    @Nested
    @DisplayName("프로필 조회")
    class Profile {

        @Test
        @DisplayName("없는 시터면 404 SITTER_NOT_FOUND")
        void rejectsMissingSitter() {
            UUID id = UUID.randomUUID();
            given(profileDao.findById(id)).willReturn(Optional.empty());

            assertThatThrownBy(() -> service().getProfile(id))
                    .isInstanceOf(BusinessException.class)
                    .satisfies(e -> assertThat(((BusinessException) e).errorCode())
                            .isEqualTo(ErrorCode.SITTER_NOT_FOUND));
        }

        @Test
        @DisplayName("시터 + 자식 컬렉션 + 후기를 조립해 반환한다")
        void assemblesProfile() {
            UUID id = UUID.randomUUID();
            Sitter sitter = Sitter.builder()
                    .id(id).userId(UUID.randomUUID()).name("김시터")
                    .experience("5년").location("서울").status(SitterStatus.APPROVED)
                    .build();
            given(profileDao.findById(id)).willReturn(Optional.of(sitter));
            given(profileDao.findPetTypes(id)).willReturn(List.of("강아지", "고양이"));
            given(profileDao.findAvailableDates(id)).willReturn(List.of(LocalDate.of(2026, 8, 1)));
            given(profileDao.findCareTypesOffered(id)).willReturn(List.of("고양이 방문 돌봄 전문가"));
            given(profileDao.findReviews(id)).willReturn(List.of(Review.builder()
                    .id(UUID.randomUUID()).sitterId(id).rating(5).comment("최고예요")
                    .createdAt(OffsetDateTime.now()).build()));

            SitterProfileResponse res = service().getProfile(id);

            assertThat(res.sitterId()).isEqualTo(id);
            assertThat(res.name()).isEqualTo("김시터");
            assertThat(res.availablePetTypes()).containsExactly("강아지", "고양이");
            assertThat(res.availableDates()).containsExactly(LocalDate.of(2026, 8, 1));
            assertThat(res.careTypesOffered()).containsExactly("고양이 방문 돌봄 전문가");
            assertThat(res.reviews()).hasSize(1);
            assertThat(res.reviews().get(0).rating()).isEqualTo(5);
            assertThat(res.reviews().get(0).comment()).isEqualTo("최고예요");
        }
    }
}
