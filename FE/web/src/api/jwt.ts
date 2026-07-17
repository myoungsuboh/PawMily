/**
 * 액세스 토큰(JWT) 페이로드 읽기 — <b>UX 목적 전용</b>.
 *
 * <p>skills/frontEnd/routing-routing-auth.md 규칙 5:
 * "클라이언트 권한 판단은 신뢰하지 않는다: 가드·화면의 권한 분기는 UX(메뉴·버튼 노출)용일 뿐이다.
 *  실제 강제는 서버가 모든 요청에서 다시 검증한다."
 *
 * <p>따라서 여기서 <b>서명을 검증하지 않는다</b>. 검증은 서버가 한다.
 * 이 값은 "어느 화면을 보여줄지" 정하는 데만 쓰고, 데이터 접근 권한의 근거로 쓰지 않는다.
 */
import type { UserRole } from '@/types/auth'

interface AccessTokenPayload {
  sub?: string
  role?: string
  exp?: number
}

/** base64url → JSON. 실패하면 null (위조/손상 토큰은 서버가 어차피 거부한다). */
const decodePayload = (token: string): AccessTokenPayload | null => {
  const parts = token.split('.')
  if (parts.length !== 3) return null
  try {
    const base64 = parts[1].replace(/-/g, '+').replace(/_/g, '/')
    const json = decodeURIComponent(
      atob(base64)
        .split('')
        .map((c) => `%${`00${c.charCodeAt(0).toString(16)}`.slice(-2)}`)
        .join(''),
    )
    return JSON.parse(json) as AccessTokenPayload
  } catch {
    return null
  }
}

/** 토큰에서 userId(sub) 추출. */
export const readUserId = (token: string): string | null => decodePayload(token)?.sub ?? null

/** 토큰에서 role 추출 — 화면 분기용. */
export const readRole = (token: string): UserRole | null => {
  const role = decodePayload(token)?.role
  return role === 'pet_owner' || role === 'pet_sitter' || role === 'admin' ? role : null
}
