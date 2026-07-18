/**
 * 시터 등록/심사 API 호출 (SVC-09 시터 관리 서비스).
 *
 * skills/frontEnd/src-components-project-architecture.md 규칙 3: Api 접미사로 export
 * 엔드포인트는 1_spack.md §1 정의를 따른다.
 */
import client from '@/api/client'
import { SERVICE } from '@/api/endpoints'

const BASE = SERVICE.sitter

export type SitterRegistrationStatus = 'PENDING' | 'APPROVED' | 'REJECTED'

/** POST /api/v1/sitters/registrations 요청 본문 (1_spack.md) */
export interface SitterRegistrationInput {
  userId: string
  name: string
  experience: string
  careStyle?: string | null
  availablePetTypes: string[]
  location: string
}

export interface SitterRegistrationResult {
  sitterId: string
  status: SitterRegistrationStatus
}

/** POST /api/v1/sitters/registrations — 시터 등록 신청 (201) */
export const registerSitterApi = async (
  input: SitterRegistrationInput,
): Promise<SitterRegistrationResult> => {
  const { data } = await client.post<SitterRegistrationResult>(
    `${BASE}/api/v1/sitters/registrations`,
    input,
  )
  return data
}

/**
 * PATCH /api/v1/sitters/{sitterId}/status — 심사 상태 변경 (운영팀, 200).
 * 운영팀(admin) 전용 — 일반 사용자 화면에서는 쓰지 않으나 API 계약상 제공한다.
 */
export const changeSitterStatusApi = async (
  sitterId: string,
  status: 'APPROVED' | 'REJECTED',
): Promise<SitterRegistrationResult> => {
  const { data } = await client.patch<SitterRegistrationResult>(
    `${BASE}/api/v1/sitters/${sitterId}/status`,
    { status },
  )
  return data
}
