/**
 * 돌봄일지 API 호출 (SVC-06 돌봄 진행 서비스).
 *
 * skills/frontEnd/src-components-project-architecture.md 규칙 3: Api 접미사로 export
 */
import client from '@/api/client'
import { SERVICE } from '@/api/endpoints'
import type { DailyLogCreateInput, DailyLogResult } from '@/types/dailylog'

const BASE = SERVICE.careProgress

/** POST /api/v1/carebookings/{bookingId}/dailylogs — 돌봄일지 작성 (201) */
export const createDailyLogApi = async (
  bookingId: string,
  input: DailyLogCreateInput,
): Promise<DailyLogResult> => {
  const { data } = await client.post<DailyLogResult>(
    `${BASE}/api/v1/carebookings/${bookingId}/dailylogs`,
    input,
  )
  return data
}
