/**
 * 사전 미팅 관련 타입 — 1_spack.md POST /carebookings/{id}/premeetings 정의를 따른다.
 */

/** 미팅 상태 */
export type PreMeetingStatus = 'PENDING' | 'ACCEPTED' | 'COMPLETED' | 'CANCELLED'

/** POST .../premeetings 요청 본문 */
export interface PreMeetingCreateInput {
  /** 예정된 미팅 시각 (UTC ISO-8601, future) */
  scheduledTime: string
}

/** POST(201) 응답 {meetingId, bookingId, status} */
export interface PreMeetingResult {
  meetingId: string
  bookingId: string
  status: PreMeetingStatus
}
