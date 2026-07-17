/**
 * 인증 관련 타입.
 *
 * 값은 1_spack.md ENT-18 User 정의를 따른다 — 소문자 wire value.
 * (2_ddd.md 는 대문자로 적고 있으나 API 계약은 1_spack 이 권위 —
 *  _workspace/spec-conflicts.md 충돌 D)
 */
export type UserRole = 'pet_owner' | 'pet_sitter' | 'admin'

/** 회원가입 시 사용자가 직접 고를 수 있는 역할 (admin 제외). */
export type SelectableRole = Extract<UserRole, 'pet_owner' | 'pet_sitter'>

export type SocialProvider = 'GOOGLE' | 'KAKAO'
