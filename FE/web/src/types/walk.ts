/**
 * 산책 기록 관련 타입 — 1_spack.md walks/start, walks/end, GET walks 정의를 따른다.
 */

/** 산책 경로 GPS 좌표 */
export interface WalkPathPoint {
  latitude: number
  longitude: number
  /** walks/end 요청에만 포함 (UTC ISO) */
  timestamp?: string | null
}

/** GET .../walks 응답 {walkId, startTime, endTime, pathPoints}. 산책 없으면 walkId=null. */
export interface WalkResult {
  walkId: string | null
  startTime: string | null
  endTime: string | null
  pathPoints: WalkPathPoint[]
}

/** POST .../walks/start 응답 */
export interface WalkStartResult {
  walkId: string
  startTime: string
}

/** POST .../walks/end 응답 */
export interface WalkEndResult {
  walkId: string
  endTime: string
  mapImageUrl?: string | null
}
