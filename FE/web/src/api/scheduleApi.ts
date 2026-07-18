/**
 * 돌봄 일정 API 호출 (SVC-05 돌봄 일정 서비스).
 *
 * skills/frontEnd/src-components-project-architecture.md 규칙 3: Api 접미사로 export
 * 엔드포인트는 1_spack.md §1 정의를 따른다.
 */
import client from '@/api/client'
import { SERVICE } from '@/api/endpoints'
import type { CareScheduleCreateInput, CareScheduleResult } from '@/types/schedule'

const BASE = SERVICE.careSchedule

/** POST /api/v1/careschedules — 돌봄 일정 등록 (201) */
export const createScheduleApi = async (
  input: CareScheduleCreateInput,
): Promise<CareScheduleResult> => {
  const { data } = await client.post<CareScheduleResult>(`${BASE}/api/v1/careschedules`, input)
  return data
}
