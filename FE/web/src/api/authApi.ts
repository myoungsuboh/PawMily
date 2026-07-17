/**
 * 인증 API 호출 (SVC-08 사용자 인증 서비스).
 *
 * skills/frontEnd/src-components-project-architecture.md 규칙 3:
 * "모든 API 호출 함수는 Api 접미사로 export한다"
 *
 * 엔드포인트는 1_spack.md §1 정의를 그대로 따른다.
 * base URL 은 서비스마다 다르므로 SERVICE.userAuth 를 붙인다 (endpoints.ts 주석 참조).
 */
import client from '@/api/client'
import { SERVICE } from '@/api/endpoints'
import type { UserRole } from '@/types/auth'

const BASE = SERVICE.userAuth

/** POST /api/v1/auth/social/{google,kakao}/login 응답 (1_spack.md) */
export interface LoginResult {
  userId: string
  accessToken: string
  /** 웹에서는 HttpOnly 쿠키를 쓰므로 이 값은 저장하지 않는다 (jwt-refresh-rotation 규칙 5) */
  refreshToken: string
}

/** PUT /api/v1/users/{userId}/role 응답 */
export interface RoleResult {
  userId: string
  role: UserRole
}

/** 소셜 로그인 (Google) — 요청 본문: { idToken } */
export const googleLoginApi = async (idToken: string): Promise<LoginResult> => {
  const { data } = await client.post<LoginResult>(`${BASE}/api/v1/auth/social/google/login`, { idToken })
  return data
}

/** 소셜 로그인 (Kakao) — 요청 본문: { accessToken } */
export const kakaoLoginApi = async (accessToken: string): Promise<LoginResult> => {
  const { data } = await client.post<LoginResult>(`${BASE}/api/v1/auth/social/kakao/login`, { accessToken })
  return data
}

/**
 * 사용자 역할 선택 — PUT /api/v1/users/{userId}/role
 *
 * 스펙상 요청 허용 값은 pet_owner|pet_sitter (admin 불가).
 */
export const changeRoleApi = async (
  userId: string,
  role: Extract<UserRole, 'pet_owner' | 'pet_sitter'>,
): Promise<RoleResult> => {
  const { data } = await client.put<RoleResult>(`${BASE}/api/v1/users/${userId}/role`, { role })
  return data
}

/**
 * 토큰 갱신 — POST /api/v1/auth/token/refresh
 *
 * 리프레시 토큰은 HttpOnly 쿠키로 자동 전송되므로 본문이 비어 있다.
 * 일반 호출부는 이 함수를 직접 쓰지 않는다 — 401 시 client.ts 인터셉터가 알아서 처리한다
 * (skills/frontEnd/http-client-api-standard.md 규칙 3).
 */
export const refreshTokenApi = async (): Promise<LoginResult> => {
  const { data } = await client.post<LoginResult>(`${BASE}/api/v1/auth/token/refresh`, {})
  return data
}
