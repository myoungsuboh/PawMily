/**
 * 돌봄일지 관련 타입 — 1_spack.md POST /carebookings/{id}/dailylogs 정의를 따른다.
 */

/** POST .../dailylogs 요청 본문 */
export interface DailyLogCreateInput {
  memo: string
  /** 펫 사진 URL (선택). 설계에 파일 저장소가 없어 호스팅된 URL 을 받는다 (충돌 P). */
  imageUrl?: string | null
}

/** POST(201) 응답 {logId, bookingId, logTime} */
export interface DailyLogResult {
  logId: string
  bookingId: string
  logTime: string
}
