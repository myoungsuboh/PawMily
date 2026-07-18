/**
 * 시터 관련 타입 — 1_spack.md GET /sitters, GET /sitters/{id} 응답 정의를 따른다.
 */

/** GET /sitters 검색 파라미터 */
export interface SitterSearchParams {
  region: string
  date: string
  petType: 'DOG' | 'CAT' | 'ETC'
  careType?: 'BOARDING' | 'VISITING' | ''
  sortBy?: 'REVIEW_COUNT' | 'DISTANCE' | ''
  filters?: string[]
}

/** 검색 결과 항목 (SitterSummary) */
export interface SitterSummary {
  sitterId: string
  name: string
  rating: number | null
  careTypesOffered: string[]
}

/** 후기 요약 (ReviewSummary) */
export interface ReviewSummary {
  reviewId: string
  rating: number
  comment?: string | null
}

/** 시터 프로필 (GET /sitters/{id}) */
export interface SitterProfile {
  sitterId: string
  name: string
  profileImageUrl?: string | null
  experience?: string | null
  careStyle?: string | null
  availablePetTypes: string[]
  availableDates: string[]
  reviews: ReviewSummary[]
  careTypesOffered?: string[]
}
