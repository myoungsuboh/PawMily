package com.petcare.pet.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * GET /api/v1/users/{userId}/dashboard/sitter 응답 (story_08_2).
 *
 * <p>1_spack.md 응답 정의:
 * <pre>
 * | newBookings       | array | O | item: CareBookingSummary  | 새로운 돌봄 신청 목록 (최신순) |
 * | upcomingSchedules | array | O | item: CareScheduleSummary | 예정된 돌봄 일정 목록 (최신순) |
 * | unreadMessages    | array | O | item: MessageSummary      | 미확인 메시지 목록 (최신순) |
 * </pre>
 */
public record SitterDashboardResponse(
        List<CareBookingSummary> newBookings,
        List<CareScheduleSummary> upcomingSchedules,
        List<MessageSummary> unreadMessages) {

    /** 새로 들어온 돌봄 신청. 예시: {"bookingId", "ownerName", "petName"} */
    public record CareBookingSummary(UUID bookingId, String ownerName, String petName) {}

    /** 예정된 돌봄 일정. 예시: {"scheduleId", "date", "type"} */
    public record CareScheduleSummary(UUID scheduleId, LocalDate date, String type) {}

    /**
     * 미확인 메시지.
     *
     * <p>⚠️ <b>스펙 갭</b>: {@code MessageSummary} 스키마도 Message 엔티티도 메시징 API 도
     * 설계 어디에도 없다. 설계에서 "미확인 메시지"에 대응할 수 있는 유일한 저장소는
     * {@code Notification}(ENT-08, {@code isRead} 보유)이라 이를 매핑한다
     * ({@code notificationId}→{@code messageId}, {@code message}→{@code content}).
     *
     * <p>{@code sender} 는 Notification 에 대응 필드가 없어 채울 수 없다 — null 로 둔다.
     * 없는 데이터를 지어내지 않는다 (CLAUDE.md 규칙 3).
     * → _workspace/spec-conflicts.md 충돌 I. Phase 3 STOP 에서 사용자 확인 대상.
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record MessageSummary(UUID messageId, String sender, String content) {}
}
