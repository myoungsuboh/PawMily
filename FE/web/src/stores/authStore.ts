/**
 * 인증 상태 스토어.
 *
 * skills/frontEnd/pinia-state-management.md
 *  - 규칙 1: 여러 화면이 공유하고 화면 이동 후에도 살아야 하는 값만 전역으로
 *  - 규칙 2: 단일 출처 — 액세스 토큰의 소유자는 client.ts 한 곳뿐이다
 *  - 규칙 3: 파생 상태는 계산 (isAuthenticated, isSitter …)
 *  - 규칙 4: 변경은 액션으로만
 *  - 규칙 6: 민감정보(토큰)는 영속 저장소에 남기지 않는다
 */
import { defineStore } from 'pinia'
import { computed, ref } from 'vue'

import { changeRoleApi, googleLoginApi, kakaoLoginApi, refreshTokenApi } from '@/api/authApi'
import { getAccessToken, setAccessToken } from '@/api/client'
import { readRole } from '@/api/jwt'
import type { SelectableRole, UserRole } from '@/types/auth'

export const useAuthStore = defineStore('auth', () => {
  // ── state ──
  // 액세스 토큰은 여기 두지 않는다. 소유자는 client.ts 의 메모리 변수 한 곳뿐 (규칙 2 단일 출처).
  // 여기 복제해두면 반드시 어긋난다.
  const userId = ref<string | null>(null)
  const role = ref<UserRole | null>(null)
  /** 역할 선택을 마쳤는가 — 신규 가입자는 선택 화면을 거쳐야 한다 (story_06_2) */
  const roleConfirmed = ref(false)

  // ── computed (규칙 3: 파생 상태는 저장하지 말고 계산) ──
  const isAuthenticated = computed(() => userId.value !== null && getAccessToken() !== null)
  const isSitter = computed(() => role.value === 'pet_sitter')
  const isOwner = computed(() => role.value === 'pet_owner')

  // ── actions (규칙 4: 변경은 액션을 통해서만) ──

  const applyLogin = (result: { userId: string; accessToken: string }): void => {
    userId.value = result.userId
    // 토큰은 client.ts 가 소유 (메모리 전용, localStorage 금지)
    setAccessToken(result.accessToken)
    // 로그인 응답에는 role 이 없다 (1_spack.md) — 역할 선택 단계에서 확정된다
    roleConfirmed.value = false
  }

  const loginWithGoogle = async (idToken: string): Promise<void> => {
    applyLogin(await googleLoginApi(idToken))
  }

  const loginWithKakao = async (accessToken: string): Promise<void> => {
    applyLogin(await kakaoLoginApi(accessToken))
  }

  /** 역할 선택 (PUT /api/v1/users/{userId}/role — story_06_2) */
  const selectRole = async (selected: SelectableRole): Promise<void> => {
    if (!userId.value) throw new Error('로그인 상태가 아닙니다')
    const result = await changeRoleApi(userId.value, selected)
    role.value = result.role
    roleConfirmed.value = true
  }

  /**
   * 새로고침 후 세션 복구.
   *
   * <p>액세스 토큰은 메모리에만 있으므로 새로고침하면 사라진다 (규칙 6: 민감정보 영속화 금지).
   * 대신 HttpOnly 쿠키의 리프레시 토큰으로 재발급받아 로그인 상태를 되살린다 —
   * skills/frontEnd/routing-routing-auth.md 규칙 3:
   * "재인증은 서버측 비밀(예: httpOnly 쿠키의 갱신 토큰)으로 재발급받는다"
   *
   * <p>이게 없으면 새로고침할 때마다 로그아웃되고, HttpOnly 쿠키를 둔 의미가 없어진다.
   *
   * @returns 복구 성공 여부. 쿠키가 없거나 만료됐으면 false (정상적인 비로그인 상태).
   */
  const restoreSession = async (): Promise<boolean> => {
    if (isAuthenticated.value) return true
    try {
      const result = await refreshTokenApi()
      userId.value = result.userId
      setAccessToken(result.accessToken)
      // role 은 갱신 응답에 없으므로 액세스 토큰에서 읽는다 (화면 분기용 — 규칙 5).
      // 실제 권한 강제는 서버가 매 요청에서 다시 한다.
      role.value = readRole(result.accessToken)
      roleConfirmed.value = role.value !== null
      return true
    } catch {
      // 쿠키 없음/만료 = 그냥 비로그인 상태다. 오류가 아니다.
      return false
    }
  }

  /** 로그아웃 / 세션 만료 */
  const clear = (): void => {
    userId.value = null
    role.value = null
    roleConfirmed.value = false
    setAccessToken(null)
  }

  return {
    userId,
    role,
    roleConfirmed,
    isAuthenticated,
    isSitter,
    isOwner,
    loginWithGoogle,
    loginWithKakao,
    selectRole,
    restoreSession,
    clear,
  }
})
