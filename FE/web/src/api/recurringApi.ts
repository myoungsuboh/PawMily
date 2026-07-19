/**
 * 정기 돌봄 API 호출 (SVC-04 돌봄 예약 서비스).
 *
 * skills/frontEnd/src-components-project-architecture.md 규칙 3: Api 접미사로 export
 */
import client from '@/api/client'
import { SERVICE } from '@/api/endpoints'
import type { RecurringCreateInput, RecurringCreateResult } from '@/types/recurring'

const BASE = SERVICE.careBooking

/** POST /api/v1/recurring-carebookings — 정기 돌봄 신청 (201) */
export const createRecurringApi = async (
  input: RecurringCreateInput,
): Promise<RecurringCreateResult> => {
  const { data } = await client.post<RecurringCreateResult>(
    `${BASE}/api/v1/recurring-carebookings`,
    input,
  )
  return data
}
