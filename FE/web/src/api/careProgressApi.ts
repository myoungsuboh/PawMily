/**
 * 돌봄 진행 API 호출 (SVC-06 돌봄 진행 서비스) — 체크인/체크아웃, 산책 기록.
 *
 * skills/frontEnd/src-components-project-architecture.md 규칙 3: Api 접미사로 export
 */
import client from '@/api/client'
import { SERVICE } from '@/api/endpoints'
import type { WalkEndResult, WalkPathPoint, WalkResult, WalkStartResult } from '@/types/walk'

const BASE = SERVICE.careProgress

/** POST .../checkin — 체크인 (201). 본문 없음. */
export const checkinApi = async (bookingId: string): Promise<void> => {
  await client.post(`${BASE}/api/v1/carebookings/${bookingId}/checkin`)
}

/** POST .../checkout — 체크아웃 (201). 본문 없음. */
export const checkoutApi = async (bookingId: string): Promise<void> => {
  await client.post(`${BASE}/api/v1/carebookings/${bookingId}/checkout`)
}

/** POST .../walks/start — 산책 시작 (201). 본문 없음. */
export const walkStartApi = async (bookingId: string): Promise<WalkStartResult> => {
  const { data } = await client.post<WalkStartResult>(
    `${BASE}/api/v1/carebookings/${bookingId}/walks/start`,
  )
  return data
}

/** POST .../walks/end — 산책 종료 (200). 수집된 좌표 전송. */
export const walkEndApi = async (
  bookingId: string,
  pathPoints: WalkPathPoint[],
): Promise<WalkEndResult> => {
  const { data } = await client.post<WalkEndResult>(
    `${BASE}/api/v1/carebookings/${bookingId}/walks/end`,
    { pathPoints },
  )
  return data
}

/** GET .../walks — 산책 경로 조회 (200). */
export const getWalkApi = async (bookingId: string): Promise<WalkResult> => {
  const { data } = await client.get<WalkResult>(
    `${BASE}/api/v1/carebookings/${bookingId}/walks`,
  )
  return data
}
