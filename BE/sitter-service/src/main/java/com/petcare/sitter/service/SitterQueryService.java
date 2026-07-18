package com.petcare.sitter.service;

import com.petcare.common.error.BusinessException;
import com.petcare.common.error.ErrorCode;
import com.petcare.sitter.dao.SitterProfileDao;
import com.petcare.sitter.dao.SitterSearchDao;
import com.petcare.sitter.domain.Review;
import com.petcare.sitter.domain.Sitter;
import com.petcare.sitter.domain.search.CareTypeFilter;
import com.petcare.sitter.domain.search.PetTypeFilter;
import com.petcare.sitter.domain.search.SitterSearchCriteria;
import com.petcare.sitter.domain.search.SitterSortBy;
import com.petcare.sitter.dto.SitterProfileResponse;
import com.petcare.sitter.dto.SitterSummary;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 시터 검색·프로필 조회 (story_03_1, story_03_2).
 *
 * <p>skills/backEnd/MVC-architecture-layering.md 규칙 2: 비즈니스 로직은 서비스에
 * <p>skills/backEnd/pagination-pagination-filtering.md 규칙 5: 최대 결과 수를 서버가 강제
 * <p>검색 조건 검증(입력 신뢰 금지 — validation-bean 규칙 1,2)도 여기서 수행한다.
 */
@Service
public class SitterQueryService {

    private static final Logger log = LoggerFactory.getLogger(SitterQueryService.class);

    /** 규칙 5: 검색 결과 상한. 초과분은 잘리며, 잘렸음을 로그로 알린다 (silent cap 금지). */
    static final int MAX_SEARCH_RESULTS = 50;
    private static final int REGION_MAX_LEN = 50;
    /** 스펙 메시지: GET /sitters 400 은 code=INVALID_INPUT, message="잘못된 검색 조건입니다" */
    private static final String INVALID_SEARCH_MSG = "잘못된 검색 조건입니다";

    private final SitterSearchDao searchDao;
    private final SitterProfileDao profileDao;

    public SitterQueryService(SitterSearchDao searchDao, SitterProfileDao profileDao) {
        this.searchDao = searchDao;
        this.profileDao = profileDao;
    }

    /**
     * 시터 검색 (GET /sitters).
     *
     * @param region   필수, len&lt;=50
     * @param dateRaw  필수, YYYY-MM-DD
     * @param petType  필수, DOG|CAT|ETC
     * @param careType 선택, BOARDING|VISITING
     * @param sortByRaw 선택, REVIEW_COUNT|DISTANCE (기본 REVIEW_COUNT)
     * @param filters  선택, 추가 필터 문자열
     * @throws BusinessException INVALID_INPUT("잘못된 검색 조건입니다") — 필수 누락/형식 오류
     */
    @Transactional(readOnly = true)
    public List<SitterSummary> search(
            String region, String dateRaw, String petType, String careType, String sortByRaw, List<String> filters) {

        SitterSearchCriteria criteria = buildCriteria(region, dateRaw, petType, careType, sortByRaw, filters);

        // 충돌 L: DISTANCE 는 좌표가 없어 실제 거리 계산이 불가하다. 대체 정렬을 쓴다는 사실을
        // 운영자에게 알린다 (상한 알림과 동일하게 로그로 — silent 하지 않게).
        if (criteria.sortBy() == SitterSortBy.DISTANCE) {
            log.info("sortBy=DISTANCE 요청 — 좌표 미보유로 결정적 대체 정렬(지역명 접두 일치 후 최신순) 적용. region={}", region);
        }

        List<SitterSummary> results = searchDao.search(criteria);

        // 규칙 5 관련: 상한에 도달하면 결과가 잘렸을 수 있음을 알린다 (silent cap 금지)
        if (results.size() == MAX_SEARCH_RESULTS) {
            log.info("시터 검색 결과가 상한({})에 도달 — 일부가 잘렸을 수 있음. region={}, petType={}",
                    MAX_SEARCH_RESULTS, region, petType);
        }
        return results;
    }

    /** 쿼리 파라미터를 검증·정규화해 검색 조건을 만든다. 입력은 신뢰하지 않는다 (규칙 1). */
    private SitterSearchCriteria buildCriteria(
            String region, String dateRaw, String petType, String careType, String sortByRaw, List<String> filters) {

        // region — 필수, 길이 제한
        if (region == null || region.isBlank() || region.length() > REGION_MAX_LEN) {
            throw new BusinessException(ErrorCode.INVALID_INPUT, INVALID_SEARCH_MSG);
        }

        // date — 필수, YYYY-MM-DD
        LocalDate date;
        try {
            date = LocalDate.parse(dateRaw);
        } catch (DateTimeParseException | NullPointerException e) {
            throw new BusinessException(ErrorCode.INVALID_INPUT, INVALID_SEARCH_MSG);
        }

        // petType — 필수 enum → 인정 문자열 집합 (충돌 K)
        PetTypeFilter petTypeFilter = parseEnum(PetTypeFilter.class, petType);
        List<String> petTypeValues = petTypeFilter.acceptedValues();

        // careType — 선택 enum → 키워드들(OR, 충돌 M)
        List<String> careTypeKeywords = List.of();
        if (careType != null && !careType.isBlank()) {
            careTypeKeywords = parseEnum(CareTypeFilter.class, careType).keywords();
        }

        // sortBy — 선택 enum, 기본 REVIEW_COUNT
        SitterSortBy sortBy = SitterSortBy.REVIEW_COUNT;
        if (sortByRaw != null && !sortByRaw.isBlank()) {
            sortBy = parseEnum(SitterSortBy.class, sortByRaw);
        }

        // filter — 선택. 공백 항목 제거
        List<String> cleanFilters = filters == null ? List.of()
                : filters.stream().filter(f -> f != null && !f.isBlank()).map(String::trim).toList();

        // region 은 부분 매치(ILIKE)에 쓰이므로 LIKE 특수문자를 이스케이프한다.
        // (파라미터 바인딩으로 인젝션은 불가하나, %·_ 가 와일드카드로 해석되면 결과가 왜곡된다)
        return new SitterSearchCriteria(
                escapeLike(region.trim()), date, petTypeValues, careTypeKeywords, cleanFilters, sortBy,
                MAX_SEARCH_RESULTS);
    }

    /**
     * LIKE/ILIKE 특수문자 이스케이프 — 매퍼의 {@code ESCAPE '\'} 절과 짝을 이룬다.
     * 역슬래시를 먼저 처리해야 이어서 추가하는 이스케이프가 다시 이스케이프되지 않는다.
     */
    private String escapeLike(String raw) {
        return raw.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }

    /** wire 값(대문자 enum)은 로케일 무관하게 변환한다 — Turkish-i 버그 방지 (Locale.ROOT). */
    private <E extends Enum<E>> E parseEnum(Class<E> type, String raw) {
        if (raw == null) {
            throw new BusinessException(ErrorCode.INVALID_INPUT, INVALID_SEARCH_MSG);
        }
        try {
            return Enum.valueOf(type, raw.trim().toUpperCase(java.util.Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new BusinessException(ErrorCode.INVALID_INPUT, INVALID_SEARCH_MSG);
        }
    }

    /**
     * 시터 프로필 조회 (GET /sitters/{sitterId}).
     *
     * @throws BusinessException SITTER_NOT_FOUND (404)
     */
    @Transactional(readOnly = true)
    public SitterProfileResponse getProfile(UUID sitterId) {
        Sitter sitter = profileDao.findById(sitterId)
                .orElseThrow(() -> new BusinessException(ErrorCode.SITTER_NOT_FOUND));

        List<String> petTypes = profileDao.findPetTypes(sitterId);
        List<LocalDate> dates = profileDao.findAvailableDates(sitterId);
        List<String> careTypes = profileDao.findCareTypesOffered(sitterId);
        List<Review> reviews = profileDao.findReviews(sitterId);

        return SitterProfileResponse.from(sitter, petTypes, dates, careTypes, reviews);
    }
}
