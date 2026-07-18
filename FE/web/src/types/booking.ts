/**
 * 돌봄 예약 관련 타입 — 1_spack.md POST /carebookings, PATCH accept, GET timeline 정의를 따른다.
 */

/** 돌봄 유형 (ENT-02): 위탁/방문 */
export type CareType = 'BOARDING' | 'VISITING'

/** 돌봄 예약 상태 */
export type BookingStatus =
  | 'PENDING'
  | 'ACCEPTED'
  | 'REJECTED'
  | 'COMPLETED'
  | 'CANCELLED'
  | 'DISPUTED'

/** POST /api/v1/carebookings 요청 본문 */
export interface CareBookingCreateInput {
  ownerId: string
  sitterId: string
  petId: string
  careType: CareType
  startDate: string
  endDate: string
  /** 방문 돌봄(VISITING) 시 필수 — HH:MM */
  startTime?: string | null
  endTime?: string | null
  requests?: string | null
}

/** POST(201)·PATCH accept(200) 공통 응답 {bookingId, status} */
export interface BookingStatusResult {
  bookingId: string
  status: BookingStatus
}

/** GET timeline 응답 항목 (TimelineEvent) */
export interface TimelineEvent {
  type: string
  timestamp: string
  memo?: string | null
  imageUrl?: string | null
}
