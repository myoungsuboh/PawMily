/**
 * 라우터 — 화면 경로는 1_spack.md §5 Screens 의 route 를 그대로 따른다.
 *
 * 인증 가드는 Phase 2 Task 2.3 에서 추가한다
 * (Target Skill: skills/frontEnd/routing-routing-auth.md).
 */
import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    redirect: '/intro',
  },
  {
    // SCREEN-06 서비스 인트로 — 연결 API 없음 (1_spack.md §5)
    path: '/intro',
    name: 'intro',
    component: () => import('@/views/IntroView.vue'),
    meta: { requiresAuth: false },
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

export default router
