/**
 * 라우터 — 화면 경로는 1_spack.md §5 Screens 의 route 를 그대로 따른다.
 *
 * skills/frontEnd/routing-routing-auth.md
 *  - 규칙 1: 인증·권한은 전역 네비게이션 가드 한 곳에서 일괄 처리
 *  - 규칙 2: 공개 경로는 단일 출처로 관리
 *  - 규칙 5: 클라이언트 권한 판단은 UX 용일 뿐 — 실제 강제는 서버가 다시 검증한다
 */
import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordName, RouteRecordRaw } from 'vue-router'

import { useAuthStore } from '@/stores/authStore'

/**
 * 규칙 2: 공개 경로 단일 출처 — <b>라우트 이름</b>으로 관리한다.
 * (경로 문자열은 파라미터(/sitter/:id/profile)를 못 잡으므로 이름으로 매칭한다)
 * 시터 검색·프로필은 1_spack.md 상 🌐 익명 허용.
 */
const PUBLIC_ROUTE_NAMES: ReadonlySet<RouteRecordName> = new Set([
  'intro',
  'login',
  'sitter-search',
  'sitter-profile',
])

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
  {
    // SCREEN-07 시터 검색 — 익명 허용
    path: '/sitter/search',
    name: 'sitter-search',
    component: () => import('@/views/SitterSearchView.vue'),
  },
  {
    // SCREEN-11 시터 프로필 상세 — 익명 허용
    path: '/sitter/:sitterId/profile',
    name: 'sitter-profile',
    component: () => import('@/views/SitterProfileView.vue'),
  },
  {
    // SCREEN-08 시터 등록 및 심사 — 🔒 인증 필요 (충돌 N: 역할 하드게이트 없이 인증만)
    path: '/sitter/registration',
    name: 'sitter-registration',
    component: () => import('@/views/SitterRegistrationView.vue'),
  },
  {
    // SCREEN-13 돌봄 신청 — 보호자 전용 (POST /carebookings)
    path: '/carebookings/apply',
    name: 'carebooking-apply',
    component: () => import('@/views/CareBookingApplyView.vue'),
    meta: { roles: ['pet_owner'] },
  },
  {
    // SCREEN-14 돌봄 상세 — 보호자·시터 (GET timeline, PATCH accept). 서버가 소유권 재검증.
    path: '/carebookings/:bookingId/detail',
    name: 'carebooking-detail',
    component: () => import('@/views/CareBookingDetailView.vue'),
    meta: { roles: ['pet_owner', 'pet_sitter'] },
  },
  {
    // SCREEN-15 돌봄 일정 — 보호자 전용 (POST /careschedules)
    path: '/care-schedules',
    name: 'care-schedules',
    component: () => import('@/views/CareScheduleView.vue'),
    meta: { roles: ['pet_owner'] },
  },
  {
    // SCREEN-05 사전 미팅 예약 — 보호자 전용 (POST .../premeetings)
    path: '/carebookings/:bookingId/premeeting',
    name: 'carebooking-premeeting',
    component: () => import('@/views/PreMeetingView.vue'),
    meta: { roles: ['pet_owner'] },
  },
  {
    // SCREEN-16 정기 돌봄 설정 — 보호자 전용 (POST /recurring-carebookings)
    path: '/recurring-carebookings/settings',
    name: 'recurring-settings',
    component: () => import('@/views/RecurringSettingsView.vue'),
    meta: { roles: ['pet_owner'] },
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

/** 새로고침 후 세션 복구를 앱 생애 동안 한 번만 시도한다. */
let sessionRestoreAttempted = false

/**
 * 규칙 1: 전역 가드에서 인증 → 인증 필요 라우트 → 역할 순으로 <b>일괄</b> 검사.
 * 규칙 5: 이 검사는 UX(잘못된 화면 진입 방지)용이다. 실제 강제는 서버가 매 요청에서 다시 한다.
 */
router.beforeEach(async (to) => {
  const auth = useAuthStore()

  // 1) 공개 경로 (이름 기준)
  if (to.name && PUBLIC_ROUTE_NAMES.has(to.name)) {
    return true
  }

  // 2) 세션 복구 — 새로고침으로 메모리의 액세스 토큰이 날아간 경우,
  //    HttpOnly 쿠키의 리프레시 토큰으로 되살린다 (규칙 3). 없으면 새로고침마다 로그아웃된다.
  if (!auth.isAuthenticated && !sessionRestoreAttempted) {
    sessionRestoreAttempted = true
    await auth.restoreSession()
  }

  // 3) 인증
  if (!auth.isAuthenticated) {
    return { path: '/auth/login', query: { redirect: to.fullPath } }
  }

  // 4) 역할
  const allowed = to.meta.roles as string[] | undefined
  if (allowed && auth.role && !allowed.includes(auth.role)) {
    return auth.isSitter ? '/sitter/dashboard' : '/owner/dashboard'
  }

  return true
})

export default router
