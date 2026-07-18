package com.petcare.sitter.domain.search;

import java.util.List;

/**
 * 검색용 돌봄 유형 (GET /sitters 의 careType 파라미터, 선택).
 *
 * <p>1_spack.md: {@code enum: BOARDING|VISITING} (위탁/방문)
 *
 * <p><b>충돌 M/careType</b>: 시터가 제공하는 돌봄 유형을 나타내는 구조화 필드가 Sitter 에 없다.
 * {@code care_type_badge}(자유 문자열)에 유형 키워드가 포함되는지로 근사 매치한다.
 * 각 유형이 여러 표기로 쓰일 수 있어(예: 위탁 = "위탁"/"보딩") 키워드를 <b>리스트</b>로 둔다.
 * 매퍼는 이 키워드들을 OR 로 ILIKE 매치한다.
 */
public enum CareTypeFilter {
    BOARDING(List.of("위탁", "보딩")),
    VISITING(List.of("방문"));

    private final List<String> keywords;

    CareTypeFilter(List<String> keywords) {
        this.keywords = keywords;
    }

    /** care_type_badge ILIKE 매치에 쓰는 키워드들 (OR). */
    public List<String> keywords() {
        return keywords;
    }
}
