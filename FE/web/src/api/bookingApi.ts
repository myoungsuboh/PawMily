/**
 * 돌봄 예약 API 호출 (SVC-04 돌봄 예약 서비스).
 *
 * skills/frontEnd/src-components-project-architecture.md 규칙 3: Api 접미사로 export
 * 엔드포인트는 1_spack.md §1 정의를 따른다.
 */
import client from '@/api/client'
import { SERVICE } from '@/api/endpoints'
import type { BookingStatusResult, CareBookingCreateInput, TimelineEvent } from '@/types/booking'

const BASE = SERVICE.careBooking

/** POST /api/v1/carebookings — 돌봄 신청 (201) */
export const createBookingApi = async (
  input: CareBookingCreateInput,
): Promise<BookingStatusResult> => {
  const { data } = await client.post<BookingStatusResult>(`${BASE}/api/v1/carebookings`, input)
  return data
}

/** PATCH /api/v1/carebookings/{bookingId}/accept — 돌봄 수락 (200, 본문 없음) */
export const acceptBookingApi = async (bookingId: string): Promise<BookingStatusResult> => {
  const { data } = await client.patch<BookingStatusResult>(
    `${BASE}/api/v1/carebookings/${bookingId}/accept`,
  )
  return data
}

/** GET /api/v1/carebookings/{bookingId}/timeline — 타임라인 조회 (200) */
export const getTimelineApi = async (bookingId: string): Promise<TimelineEvent[]> => {
  const { data } = await client.get<{ timelineEvents: TimelineEvent[] }>(
    `${BASE}/api/v1/carebookings/${bookingId}/timeline`,
  )
  return data.timelineEvents
}
