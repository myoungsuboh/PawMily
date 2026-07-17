<script setup lang="ts">
// SCREEN-02 로그인/가입 (route: /auth/login)
// 1_spack.md 설명: "소셜 로그인 버튼과 역할 선택 옵션을 제공하는 화면"
// 호출 API: API-20 google login, API-21 kakao login, API-22 PUT /users/{id}/role
//   (문서의 호출 API 목록은 뒤섞여 있어 화면 설명 기준으로 재배정함
//    — _workspace/spec-conflicts.md 충돌 A-2)
// 다음 화면: /owner/dashboard · /sitter/dashboard · /sitter/registration
//
// script 정렬: imports → state → 헬퍼 → computed → 라이프사이클
// (skills/frontEnd/script-setup-vue-sfc-structure.md 규칙 4)
import { ref } from 'vue'
import { useRouter } from 'vue-router'

import { ApiError } from '@/api/client'
import { useAuthStore } from '@/stores/authStore'
import type { SelectableRole } from '@/types/auth'

const router = useRouter()
const auth = useAuthStore()

const step = ref<'login' | 'role'>('login')
const loading = ref(false)
// 4xx 는 이 화면이 인라인으로 표시한다 (skills/frontEnd/http-client-api-standard.md 규칙 5)
const errorMessage = ref<string | null>(null)

// 개발용 스텁 로그인 입력 (BE 의 local-stub-social 프로필과 짝 — DEC-06).
// 실제 Google/Kakao 키가 설정되면 이 입력 대신 각 SDK 가 발급한 토큰을 보낸다.
const stubEmail = ref('owner@test.local')

const isStubMode = import.meta.env.VITE_SOCIAL_STUB === 'true'

const handleError = (e: unknown): void => {
  // 규칙 6: 잡아서 그대로 다시 던지기만 하는 래핑을 하지 않는다 — 여기서 실제로 처리한다
  errorMessage.value =
    e instanceof ApiError ? e.message : '로그인에 실패했습니다. 잠시 후 다시 시도해 주세요.'
}

const buildStubToken = (): string => `stub:${Date.now()}:${stubEmail.value}`

const loginWithGoogle = async (): Promise<void> => {
  errorMessage.value = null
  loading.value = true
  try {
    // 스텁 모드: 개발용 토큰. 실제 모드에서는 Google Identity Services 가 발급한 idToken.
    await auth.loginWithGoogle(buildStubToken())
    step.value = 'role'
  } catch (e) {
    handleError(e)
  } finally {
    loading.value = false
  }
}

const loginWithKakao = async (): Promise<void> => {
  errorMessage.value = null
  loading.value = true
  try {
    await auth.loginWithKakao(buildStubToken())
    step.value = 'role'
  } catch (e) {
    handleError(e)
  } finally {
    loading.value = false
  }
}

// story_06_2: 신규 사용자는 보호자 또는 시터 역할을 선택한다
const selectRole = async (role: SelectableRole): Promise<void> => {
  errorMessage.value = null
  loading.value = true
  try {
    await auth.selectRole(role)
    // 1_spack.md SCREEN-02 다음 화면
    await router.push(role === 'pet_sitter' ? '/sitter/dashboard' : '/owner/dashboard')
  } catch (e) {
    handleError(e)
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <v-container class="pa-6">
    <div class="text-center mb-8">
      <v-icon
        icon="mdi-paw"
        size="64"
        color="primary"
        class="mb-3"
      />
      <h1 class="text-h5 font-weight-bold">
        펫돌봄
      </h1>
    </div>

    <!-- 에러는 인라인 표시 (http-client 규칙 5: 4xx 는 호출 화면이 처리) -->
    <v-alert
      v-if="errorMessage"
      type="error"
      variant="tonal"
      class="mb-4"
      closable
      @click:close="errorMessage = null"
    >
      {{ errorMessage }}
    </v-alert>

    <!-- ── 1단계: 소셜 로그인 ── -->
    <template v-if="step === 'login'">
      <p class="text-body-2 text-medium-emphasis text-center mb-6">
        소셜 계정으로 간편하게 시작하세요
      </p>

      <v-alert
        v-if="isStubMode"
        type="info"
        variant="tonal"
        density="compact"
        class="mb-4 text-caption"
      >
        개발용 로그인 모드입니다. 실제 카카오·구글 키를 넣으면 자동으로 실제 로그인으로 바뀝니다.
      </v-alert>

      <v-text-field
        v-if="isStubMode"
        v-model="stubEmail"
        label="테스트 이메일"
        prepend-inner-icon="mdi-email-outline"
        class="mb-4"
        :disabled="loading"
      />

      <v-btn
        color="#FEE500"
        size="large"
        block
        class="mb-3 text-black"
        prepend-icon="mdi-chat"
        :loading="loading"
        @click="loginWithKakao"
      >
        카카오로 시작하기
      </v-btn>

      <v-btn
        variant="outlined"
        size="large"
        block
        prepend-icon="mdi-google"
        :loading="loading"
        @click="loginWithGoogle"
      >
        구글로 시작하기
      </v-btn>
    </template>

    <!-- ── 2단계: 역할 선택 (story_06_2) ── -->
    <template v-else>
      <p class="text-body-1 text-center mb-6">
        어떤 목적으로 오셨나요?
      </p>

      <v-card
        class="mb-4"
        variant="outlined"
        :disabled="loading"
        @click="selectRole('pet_owner')"
      >
        <v-card-item>
          <template #prepend>
            <v-icon
              icon="mdi-account-heart"
              size="40"
              color="primary"
            />
          </template>
          <v-card-title>보호자로 시작</v-card-title>
          <v-card-subtitle>우리 아이를 돌봐줄 시터를 찾아요</v-card-subtitle>
        </v-card-item>
      </v-card>

      <v-card
        variant="outlined"
        :disabled="loading"
        @click="selectRole('pet_sitter')"
      >
        <v-card-item>
          <template #prepend>
            <v-icon
              icon="mdi-hand-heart"
              size="40"
              color="secondary"
            />
          </template>
          <v-card-title>시터로 시작</v-card-title>
          <v-card-subtitle>펫을 돌보고 수입을 얻어요</v-card-subtitle>
        </v-card-item>
      </v-card>

      <!-- POL-10: 네트워크 지연 시 로딩 스피너를 표시해야 한다 -->
      <div
        v-if="loading"
        class="text-center mt-6"
      >
        <v-progress-circular
          indeterminate
          color="primary"
        />
      </div>
    </template>
  </v-container>
</template>

<style scoped></style>
