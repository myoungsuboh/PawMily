/**
 * 시터 API 호출 (SVC-09 시터 관리 서비스).
 *
 * skills/frontEnd/src-components-project-architecture.md 규칙 3: Api 접미사로 export
 * 엔드포인트는 1_spack.md §1 정의를 따른다. 두 API 모두 익명 허용.
 */
import client from '@/api/client'
import { SERVICE } from '@/api/endpoints'
import type { SitterProfile, SitterSearchParams, SitterSummary } from '@/types/sitter'

const BASE = SERVICE.sitter

/** GET /api/v1/sitters — 시터 검색 */
export const searchSittersApi = async (params: SitterSearchParams): Promise<SitterSummary[]> => {
  const { data } = await client.get<SitterSummary[]>(`${BASE}/api/v1/sitters`, {
    params: {
      region: params.region,
      date: params.date,
      petType: params.petType,
      careType: params.careType || undefined,
      sortBy: params.sortBy || undefined,
      // filter 는 반복 파라미터로 전송 (axios 기본 직렬화: filter=a&filter=b)
      filter: params.filters && params.filters.length ? params.filters : undefined,
    },
  })
  return data
}

/** GET /api/v1/sitters/{sitterId} — 시터 프로필 조회 */
export const getSitterProfileApi = async (sitterId: string): Promise<SitterProfile> => {
  const { data } = await client.get<SitterProfile>(`${BASE}/api/v1/sitters/${sitterId}`)
  return data
}
