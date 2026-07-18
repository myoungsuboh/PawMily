package com.petcare.sitter.domain.search;

import java.time.LocalDate;
import java.util.List;

/**
 * 검증을 마친 시터 검색 조건.
 *
 * <p>컨트롤러가 쿼리 파라미터를 검증·정규화해 이 객체를 만들고, 매퍼가 동적 쿼리에 쓴다.
 * 모든 필드는 파라미터 바인딩으로 쿼리에 전달되어 인젝션이 불가능하다
 * (skills/backEnd/pagination-pagination-filtering.md 규칙 3: 화이트리스트/인젝션 방지).
 *
 * @param region      지역 (필수, ILIKE 부분 매치). <b>LIKE 특수문자가 이스케이프된</b> 값이다
 *                    (서비스에서 escape 후 전달 — 매퍼는 ESCAPE '\' 절과 함께 쓴다)
 * @param date        돌봄 희망 날짜 (필수, sitter_available_dates EXISTS 매치)
 * @param petTypeValues petType enum → 인정 문자열 집합 (충돌 K)
 * @param careTypeKeywords careType(선택) → care_type_badge ILIKE 키워드들(OR). 없으면 빈 리스트 (충돌 M)
 * @param filters     추가 필터(선택). care_type_badge 완전일치 AND 검사. 빈 리스트면 미적용
 * @param sortBy      정렬 기준 (기본 REVIEW_COUNT)
 * @param limit       최대 결과 수 (규칙 5: 상한 강제)
 */
public record SitterSearchCriteria(
        String region,
        LocalDate date,
        List<String> petTypeValues,
        List<String> careTypeKeywords,
        List<String> filters,
        SitterSortBy sortBy,
        int limit) {

    public boolean hasCareType() {
        return careTypeKeywords != null && !careTypeKeywords.isEmpty();
    }

    public boolean hasFilters() {
        return filters != null && !filters.isEmpty();
    }
}
