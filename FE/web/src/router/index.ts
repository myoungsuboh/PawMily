/**
 * 라우터 — 화면 경로는 1_spack.md §5 Screens 의 route 를 그대로 따른다.
 *
 * skills/frontEnd/routing-routing-auth.md
 *  - 규칙 1: 인증·권한은 전역 네비게이션 가드 한 곳에서 일괄 처리
 *  - 규칙 2: 공개 경로는 단일 출처로 관리
 *  - 규칙 5: 클라이언트 권한 판단은 UX 용일 뿐 — 실제 강제는 서버가 다시 검증한다
 */
import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'

import { useAuthStore } from '@/stores/authStore'

/**
 * 규칙 2: 공개 경로 단일 출처.
 * 가드는 이 목록만 참조한다 — 라우트 meta 에 같은 정보를 이중으로 두지 않는다.
 */
const PUBLIC_ROUTES: readonly string[] = ['/intro', '/auth/login']

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    redirect: '/intro',
  },
  {
    // SCREEN-06 서비스 인트로 — 연결 API 없음 (1_spack.md)
    path: '/intro',
    name: 'intro',
    component: () => import('@/views/IntroView.vue'),
  },
  {
    // SCREEN-02 로그인/가입 — 소셜 로그인 + 역할 선택
    path: '/auth/login',
    name: 'login',
    component: () => import('@/views/LoginView.vue'),
  },
  {
    // SCREEN-03 마이 펫 — 펫 목록 표시 + 등록/수정
    path: '/my-pets',
    name: 'my-pets',
    component: () => import('@/views/MyPetsView.vue'),
    meta: { roles: ['pet_owner'] },
  },
  {
    // SCREEN-04 보호자 메인 — 시터 검색, 진행 중인 돌봄, 추천 시터
    path: '/owner/dashboard',
    name: 'owner-dashboard',
    component: () => import('@/views/OwnerDashboardView.vue'),
    meta: { roles: ['pet_owner'] },
  },
  {
    // SCREEN-10 시터 메인 — 새 돌봄 신청, 예정 일정, 미확인 알림
    path: '/sitter/dashboard',
    name: 'sitter-dashboard',
    component: () => import('@/views/SitterDashboardView.vue'),
    meta: { roles: ['pet_sitter'] },
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

/**
 * 규칙 1: 전역 가드에서 인증 → 인증 필요 라우트 → 역할 순으로 <b>일괄</b> 검사.
 * 화면마다 즉석 검사를 흩뿌리지 않는다.
 *
 * 규칙 5: 이 검사는 UX(잘못된 화면 진입 방지)용이다. 서버가 모든 요청에서 다시 검증하므로
 * 클라이언트를 우회해도 데이터는 보호된다 — 실제 강제는 서버가 한다.
 */
/** 새로고침 후 세션 복구를 앱 생애 동안 한 번만 시도한다. */
let sessionRestoreAttempted = false

router.beforeEach(async (to) => {
  const auth = useAuthStore()

  // 1) 공개 경로
  if (PUBLIC_ROUTES.includes(to.path)) {
    return true
  }

  // 2) 세션 복구 — 새로고침으로 메모리의 액세스 토큰이 날아간 경우,
  //    HttpOnly 쿠키의 리프레시 토큰으로 되살린다 (규칙 3).
  //    이게 없으면 새로고침할 때마다 로그아웃된다.
  if (!auth.isAuthenticated && !sessionRestoreAttempted) {
    sessionRestoreAttempted = true
    await auth.restoreSession()
  }

  // 3) 인증
  if (!auth.isAuthenticated) {
    // 로그인 후 원래 가려던 곳으로 돌아올 수 있게 기록
    return { path: '/auth/login', query: { redirect: to.fullPath } }
  }

  // 4) 역할
  const allowed = to.meta.roles as string[] | undefined
  if (allowed && auth.role && !allowed.includes(auth.role)) {
    // 역할에 맞는 홈으로 되돌린다 (보호자가 시터 화면에 들어가는 등)
    return auth.isSitter ? '/sitter/dashboard' : '/owner/dashboard'
  }

  return true
})

export default router
