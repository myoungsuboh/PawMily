/**
 * 펫 관련 타입 — 1_spack.md ENT-10 Pet 정의를 따른다.
 */

/** 1_spack.md ENT-10: enum MALE|FEMALE|UNKNOWN */
export type PetGender = 'MALE' | 'FEMALE' | 'UNKNOWN'

/** 서버 응답 (PetResponse) */
export interface Pet {
  petId: string
  name: string
  species: string
  breed?: string | null
  birthDate: string
  gender: PetGender
  neutered: boolean
  personality?: string | null
  walkHabits?: string | null
  notes?: string | null
  medicalHistory?: string | null
  profileImageUrl?: string | null
}

/**
 * POST /api/v1/pets 요청 본문.
 * 필수: ownerId, name(len<=20), species, birthDate(YYYY-MM-DD)
 */
export interface PetCreateInput {
  ownerId: string
  name: string
  species: string
  breed?: string | null
  birthDate: string
  gender?: PetGender
  neutered?: boolean
  personality?: string | null
  walkHabits?: string | null
  notes?: string | null
  medicalHistory?: string | null
}

/** PATCH /api/v1/pets/{petId} 요청 본문 — 모든 필드 선택(부분 수정) */
export type PetUpdateInput = Partial<Omit<PetCreateInput, 'ownerId'>>
