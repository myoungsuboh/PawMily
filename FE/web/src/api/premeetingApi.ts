/**
 * 사전 미팅 API 호출 (SVC-04 돌봄 예약 서비스).
 *
 * skills/frontEnd/src-components-project-architecture.md 규칙 3: Api 접미사로 export
 */
import client from '@/api/client'
import { SERVICE } from '@/api/endpoints'
import type { PreMeetingCreateInput, PreMeetingResult } from '@/types/premeeting'

const BASE = SERVICE.careBooking

/** POST /api/v1/carebookings/{bookingId}/premeetings — 사전 미팅 예약 (201) */
export const createPreMeetingApi = async (
  bookingId: string,
  input: PreMeetingCreateInput,
): Promise<PreMeetingResult> => {
  const { data } = await client.post<PreMeetingResult>(
    `${BASE}/api/v1/carebookings/${bookingId}/premeetings`,
    input,
  )
  return data
}
