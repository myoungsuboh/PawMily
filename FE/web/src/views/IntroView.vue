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
  <v-container class="fill-height d-flex flex-column justify-center align-center text-center">
    <v-icon
      icon="mdi-paw"
      size="96"
      color="primary"
      class="mb-6"
    />

    <h1 class="text-h4 font-weight-bold mb-2">
      펫돌봄
    </h1>
    <p class="text-body-1 text-medium-emphasis mb-8">
      믿을 수 있는 펫시터와 우리 아이를 연결해 드려요
    </p>

    <v-btn
      color="primary"
      size="large"
      block
      max-width="320"
      @click="goToLogin"
    >
      시작하기
    </v-btn>
  </v-container>
</template>

<style scoped>
.fill-height {
  min-height: 100vh;
}
</style>
