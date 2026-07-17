/**
 * 펫 API 호출 (SVC-10 펫 관리 서비스).
 *
 * skills/frontEnd/src-components-project-architecture.md 규칙 3: Api 접미사로 export
 * 엔드포인트는 1_spack.md §1 정의를 따른다.
 */
import client from '@/api/client'
import { SERVICE } from '@/api/endpoints'
import type { Pet, PetCreateInput, PetUpdateInput } from '@/types/pet'

const BASE = SERVICE.pet

/** POST /api/v1/pets — 펫 프로필 등록 (201) */
export const createPetApi = async (input: PetCreateInput): Promise<Pet> => {
  const { data } = await client.post<Pet>(`${BASE}/api/v1/pets`, input)
  return data
}

/** PATCH /api/v1/pets/{petId} — 펫 프로필 수정 (200) */
export const updatePetApi = async (petId: string, input: PetUpdateInput): Promise<Pet> => {
  const { data } = await client.patch<Pet>(`${BASE}/api/v1/pets/${petId}`, input)
  return data
}

/**
 * GET /api/v1/pets?ownerId= — 마이 펫 목록.
 * 스펙 외 조회 보강 (_workspace/decisions.md DEC-09) — SCREEN-03 이 목록 표시를 요구한다.
 */
export const listPetsApi = async (ownerId: string): Promise<Pet[]> => {
  const { data } = await client.get<Pet[]>(`${BASE}/api/v1/pets`, { params: { ownerId } })
  return data
}
