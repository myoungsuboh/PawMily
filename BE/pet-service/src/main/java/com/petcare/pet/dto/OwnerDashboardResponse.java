package com.petcare.pet.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * GET /api/v1/users/{userId}/dashboard/owner 응답 (story_08_1).
 *
 * <p>1_spack.md 응답 정의:
 * <pre>
 * | sitterSearch       | object | O | see SitterSearch | 시터 검색 필터 정보 |
 * | ongoingCare        | object | - | see OngoingCare  | 진행 중인 돌봄 요약 정보 |
 * | recommendedSitters | array  | O | item: Sitter     | 추천 시터 목록 |
 * </pre>
 * 예시: {"sitterSearch": {"region": "서울", "date": "2024-07-20", "petType": "강아지"},
 *        "ongoingCare": {"bookingId": "...", "sitterName": "김시터", "dailyLogArrived": true},
 *        "recommendedSitters": [{"sitterId": "...", "name": "박시터", "rating": 4.8}]}
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record OwnerDashboardResponse(
        SitterSearch sitterSearch,
        OngoingCare ongoingCare,
        List<RecommendedSitter> recommendedSitters) {

    /**
     * 시터 검색 필터의 기본값 — 화면 상단 검색창을 미리 채워 준다 (story_08_1).
     *
     * <p>region 은 보호자의 활동 지역을 알 수 있는 출처가 설계에 없어 null 로 둔다
     * (User 엔티티에 지역 필드가 없음). date 는 오늘, petType 은 보유 펫의 종을 쓴다.
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record SitterSearch(String region, LocalDate date, String petType) {}

    /** 진행 중인 돌봄 요약. 없으면 null (스펙상 선택 필드). */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record OngoingCare(UUID bookingId, String sitterName, Boolean dailyLogArrived) {}

    /** 추천 시터. */
    public record RecommendedSitter(UUID sitterId, String name, Double rating) {}
}
