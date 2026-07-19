<script setup lang="ts">
// SFC 블록 순서: <script setup> → <template> → <style>
// (skills/frontEnd/script-setup-vue-sfc-structure.md 규칙 1)
import { storeToRefs } from 'pinia'
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'

import { useAuthStore } from '@/stores/authStore'
import { useNotificationStore } from '@/stores/notificationStore'

const notification = useNotificationStore()
// storeToRefs 로 반응성을 유지한 채 구독 (pinia-state-management 규칙 5)
const { message, visible } = storeToRefs(notification)

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

// 브랜드 상단바(껍데기)는 풀스크린 진입 화면에서는 숨긴다.
const HERO_ROUTES = new Set(['intro', 'login'])
// 각 역할의 홈(메인) — 여기선 뒤로가기를 감춰 깔끔하게 둔다.
const HOME_ROUTES = new Set(['owner-dashboard', 'sitter-dashboard'])

const showChrome = computed(() => !!route.name && !HERO_ROUTES.has(route.name as string))
const isHome = computed(() => !!route.name && HOME_ROUTES.has(route.name as string))

// 홈 버튼: 로그인 역할에 맞는 메인으로, 미인증이면 인트로로.
const goHome = (): void => {
  if (!auth.isAuthenticated) {
    void router.push('/intro')
    return
  }
  void router.push(auth.isSitter ? '/sitter/dashboard' : '/owner/dashboard')
}
</script>

<template>
  <VApp>
    <!-- ── 브랜드 상단바 = 앱의 껍데기(chrome) ── -->
    <VAppBar
      v-if="showChrome"
      class="brand-bar"
      height="62"
      flat
    >
      <template
        v-if="!isHome"
        #prepend
      >
        <VBtn
          icon="mdi-chevron-left"
          variant="text"
          class="brand-nav-btn"
          aria-label="뒤로"
          @click="router.back()"
        />
      </template>

      <VAppBarTitle>
        <div
          class="brand-wordmark"
          role="button"
          tabindex="0"
          @click="goHome"
          @keydown.enter="goHome"
        >
          <span class="brand-logo">
            <VIcon
              icon="mdi-paw"
              size="20"
            />
          </span>
          <span class="brand-name font-display">펫돌봄</span>
        </div>
      </VAppBarTitle>

      <template #append>
        <VBtn
          v-if="!isHome"
          icon="mdi-home-heart"
          variant="text"
          class="brand-nav-btn"
          aria-label="홈으로"
          @click="goHome"
        />
      </template>
    </VAppBar>

    <VMain>
      <router-view v-slot="{ Component }">
        <transition
          name="page"
          mode="out-in"
        >
          <component :is="Component" />
        </transition>
      </router-view>
    </VMain>

    <!--
      전역 오류 알림 — 네트워크 단절·5xx 처럼 사용자가 손쓸 수 없는 오류만 여기로 온다
      (skills/frontEnd/http-client-api-standard.md 규칙 5)
    -->
    <VSnackbar
      v-model="visible"
      color="error"
      :timeout="5000"
      location="top"
    >
      {{ message }}
      <template #actions>
        <VBtn
          variant="text"
          @click="notification.dismiss()"
        >
          닫기
        </VBtn>
      </template>
    </VSnackbar>
  </VApp>
</template>

<style scoped>
/* 반투명 크림 유리 느낌의 브랜드바 — tokens.css 의 의미 토큰 참조 */
.brand-bar {
  background: rgba(255, 248, 241, 0.82) !important;
  backdrop-filter: blur(12px);
  -webkit-backdrop-filter: blur(12px);
  border-bottom: 1.5px solid var(--color-line);
  box-shadow: var(--shadow-xs);
}

.brand-wordmark {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  text-decoration: none;
  cursor: pointer;
}

/* 발바닥 로고를 감싼 말랑한 코랄 원 */
.brand-logo {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 34px;
  height: 34px;
  border-radius: var(--radius-pill);
  background: linear-gradient(140deg, var(--coral-400), var(--coral-600));
  color: #fff;
  box-shadow: var(--shadow-primary);
}

.brand-name {
  font-size: 1.25rem;
  color: var(--color-primary-strong);
  letter-spacing: 0.5px;
}

.brand-nav-btn {
  color: var(--color-muted);
}

/* 페이지 전환 — 살짝 떠오르며 부드럽게 */
.page-enter-active,
.page-leave-active {
  transition:
    opacity var(--dur-base) var(--ease-smooth),
    transform var(--dur-base) var(--ease-smooth);
}
.page-enter-from {
  opacity: 0;
  transform: translateY(10px);
}
.page-leave-to {
  opacity: 0;
  transform: translateY(-6px);
}
</style>
