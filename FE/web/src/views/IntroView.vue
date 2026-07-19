<script setup lang="ts">
// SCREEN-06 서비스 인트로 (route: /intro) — 1_spack.md §5
// 연결 API 없음(정적 화면). 로그인 진입점은 Phase 2 에서 연결한다.
//
// script 내부 정렬: imports → props/emits → state → 헬퍼 → computed → watch → 라이프사이클
// (skills/frontEnd/script-setup-vue-sfc-structure.md 규칙 4)
import { useRouter } from 'vue-router'

const router = useRouter()

// 함수는 arrow function 으로 선언 (규칙 2)
const goToLogin = (): void => {
  router.push('/auth/login')
}
</script>

<template>
  <VContainer class="intro pa-6 d-flex flex-column align-center justify-center text-center">
    <!-- 둥실둥실 떠다니는 장식 발바닥 -->
    <VIcon
      icon="mdi-paw"
      class="deco deco--1 floaty"
      size="34"
    />
    <VIcon
      icon="mdi-paw"
      class="deco deco--2 floaty-slow"
      size="22"
    />
    <VIcon
      icon="mdi-heart"
      class="deco deco--3 floaty"
      size="20"
    />
    <VIcon
      icon="mdi-paw"
      class="deco deco--4 floaty-slow"
      size="26"
    />

    <!-- 마스코트 -->
    <div class="mascot floaty pop-in">
      <VIcon
        icon="mdi-paw"
        size="76"
      />
    </div>

    <h1 class="intro__title font-display pop-in">
      펫돌봄
    </h1>
    <p class="intro__sub pop-in">
      믿을 수 있는 펫시터와<br>
      우리 아이를 연결해 드려요 🐾
    </p>

    <!-- 특징 뱃지 -->
    <div class="intro__badges pop-in">
      <span class="badge"><VIcon
        icon="mdi-shield-check"
        size="16"
      /> 안심 심사</span>
      <span class="badge"><VIcon
        icon="mdi-image-multiple"
        size="16"
      /> 실시간 돌봄일지</span>
      <span class="badge"><VIcon
        icon="mdi-map-marker-path"
        size="16"
      /> 산책 경로</span>
    </div>

    <VBtn
      class="intro__cta pop-in"
      color="primary"
      size="x-large"
      rounded="pill"
      block
      append-icon="mdi-arrow-right"
      @click="goToLogin"
    >
      시작하기
    </VBtn>
    <div class="intro__hint pop-in">
      카카오 · 구글로 3초 만에 시작해요
    </div>
  </VContainer>
</template>

<style scoped>
.intro {
  position: relative;
  min-height: 100vh;
  max-width: 460px;
  margin-inline: auto;
  overflow: hidden;
}

/* 마스코트 — 말랑한 코랄 그라데이션 원 안의 발바닥 */
.mascot {
  display: grid;
  place-items: center;
  width: 128px;
  height: 128px;
  margin-bottom: 22px;
  border-radius: var(--radius-pill);
  color: #fff;
  background: linear-gradient(145deg, var(--coral-400) 0%, var(--coral-600) 100%);
  box-shadow:
    0 18px 38px rgba(242, 110, 69, 0.4),
    inset 0 -6px 14px rgba(184, 70, 31, 0.25);
}
.mascot::after {
  /* 반짝이는 하이라이트 */
  content: '';
  position: absolute;
  width: 34px;
  height: 34px;
  border-radius: var(--radius-pill);
  background: rgba(255, 255, 255, 0.5);
  filter: blur(2px);
  transform: translate(30px, -34px);
}

.intro__title {
  font-size: clamp(2.6rem, 12vw, 3.4rem);
  color: var(--color-primary-strong);
  margin: 0 0 6px;
  letter-spacing: 1px;
}

.intro__sub {
  font-size: clamp(1rem, 4.4vw, 1.18rem);
  line-height: 1.6;
  color: var(--color-text);
  margin: 0 0 22px;
  font-weight: 500;
}

.intro__badges {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  justify-content: center;
  margin-bottom: 34px;
}
.badge {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 7px 13px;
  border-radius: var(--radius-pill);
  background: var(--color-surface);
  border: 1.5px solid var(--color-line);
  box-shadow: var(--shadow-xs);
  font-size: 0.82rem;
  font-weight: 600;
  color: var(--color-text);
}
.badge :deep(.v-icon) {
  color: var(--color-secondary);
}

.intro__cta {
  max-width: 340px;
  font-size: 1.12rem;
  height: 60px;
}

.intro__hint {
  margin-top: 14px;
  font-size: 0.86rem;
  color: var(--color-muted);
}

/* 장식 발바닥 — 화면 모서리에 은은하게 */
.deco {
  position: absolute;
  color: var(--coral-300);
  opacity: 0.55;
  pointer-events: none;
}
.deco--1 {
  top: 8%;
  left: 12%;
  transform: rotate(-18deg);
}
.deco--2 {
  top: 16%;
  right: 14%;
  color: var(--mint-300);
  transform: rotate(20deg);
}
.deco--3 {
  bottom: 20%;
  left: 10%;
  color: var(--blush-300);
}
.deco--4 {
  bottom: 12%;
  right: 12%;
  color: var(--butter-500);
  transform: rotate(12deg);
}

/* 등장 애니메이션 시차 */
.mascot {
  animation-delay: 0s;
}
.intro__title.pop-in {
  animation-delay: 0.06s;
}
.intro__sub.pop-in {
  animation-delay: 0.12s;
}
.intro__badges.pop-in {
  animation-delay: 0.18s;
}
.intro__cta.pop-in {
  animation-delay: 0.24s;
}
.intro__hint.pop-in {
  animation-delay: 0.3s;
}
</style>
