package com.petcare.sitter.domain.search;

/**
 * 검색 결과 정렬 기준 (GET /sitters 의 sortBy 파라미터, 선택).
 *
 * <p>1_spack.md: {@code enum: REVIEW_COUNT|DISTANCE} (후기 많은 순, 가까운 순)
 *
 * <p><b>충돌 L</b>: {@link #DISTANCE} 는 좌표 데이터가 없어 실제 거리 계산이 불가능하다.
 * REVIEW_COUNT 는 정상 구현되고, DISTANCE 는 결정적 대체 정렬로 처리한다
 * (가짜 거리를 지어내지 않는다). → _workspace/spec-conflicts.md 충돌 L
 */
public enum SitterSortBy {
    REVIEW_COUNT,
    DISTANCE
}
