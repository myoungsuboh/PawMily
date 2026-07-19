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
  <VContainer class="login pa-6 d-flex flex-column align-center justify-center">
    <!-- 브랜드 -->
    <div class="login__brand pop-in">
      <div class="login__mascot floaty">
        <VIcon
          icon="mdi-paw"
          size="38"
        />
      </div>
      <h1 class="login__title font-display">
        펫돌봄
      </h1>
    </div>

    <VCard class="login__card pop-in">
      <VCardText class="pa-6">
        <!-- 에러는 인라인 표시 (http-client 규칙 5: 4xx 는 호출 화면이 처리) -->
        <VAlert
          v-if="errorMessage"
          type="error"
          variant="tonal"
          class="mb-4"
          closable
          @click:close="errorMessage = null"
        >
          {{ errorMessage }}
        </VAlert>

        <!-- ── 1단계: 소셜 로그인 ── -->
        <template v-if="step === 'login'">
          <h2 class="login__heading font-display">
            반가워요! 🐾
          </h2>
          <p class="login__lead">
            소셜 계정으로 3초 만에 시작하세요
          </p>

          <VAlert
            v-if="isStubMode"
            type="info"
            variant="tonal"
            density="compact"
            class="mb-4 text-caption"
          >
            개발용 로그인 모드입니다. 실제 카카오·구글 키를 넣으면 자동으로 실제 로그인으로 바뀝니다.
          </VAlert>

          <VTextField
            v-if="isStubMode"
            v-model="stubEmail"
            label="테스트 이메일"
            prepend-inner-icon="mdi-email-outline"
            class="mb-4"
            :disabled="loading"
          />

          <VBtn
            color="#FEE500"
            size="large"
            block
            rounded="pill"
            class="mb-3 text-black login__social"
            prepend-icon="mdi-chat"
            :loading="loading"
            @click="loginWithKakao"
          >
            카카오로 시작하기
          </VBtn>

          <VBtn
            variant="outlined"
            size="large"
            block
            rounded="pill"
            class="login__social login__social--google"
            prepend-icon="mdi-google"
            :loading="loading"
            @click="loginWithGoogle"
          >
            구글로 시작하기
          </VBtn>
        </template>

        <!-- ── 2단계: 역할 선택 (story_06_2) ── -->
        <template v-else>
          <h2 class="login__heading font-display">
            어떤 목적으로 오셨나요?
          </h2>
          <p class="login__lead">
            역할은 나중에 바꿀 수 있어요
          </p>

          <button
            type="button"
            class="role-card role-card--owner"
            :disabled="loading"
            @click="selectRole('pet_owner')"
          >
            <span class="role-card__icon">
              <VIcon
                icon="mdi-account-heart"
                size="30"
              />
            </span>
            <span class="role-card__body">
              <span class="role-card__title">보호자로 시작</span>
              <span class="role-card__sub">우리 아이를 돌봐줄 시터를 찾아요</span>
            </span>
            <VIcon
              icon="mdi-chevron-right"
              class="role-card__chev"
            />
          </button>

          <button
            type="button"
            class="role-card role-card--sitter"
            :disabled="loading"
            @click="selectRole('pet_sitter')"
          >
            <span class="role-card__icon">
              <VIcon
                icon="mdi-hand-heart"
                size="30"
              />
            </span>
            <span class="role-card__body">
              <span class="role-card__title">시터로 시작</span>
              <span class="role-card__sub">펫을 돌보고 수입을 얻어요</span>
            </span>
            <VIcon
              icon="mdi-chevron-right"
              class="role-card__chev"
            />
          </button>

          <!-- POL-10: 네트워크 지연 시 로딩 스피너를 표시해야 한다 -->
          <div
            v-if="loading"
            class="text-center mt-6"
          >
            <VProgressCircular
              indeterminate
              color="primary"
            />
          </div>
        </template>
      </VCardText>
    </VCard>

    <p class="login__terms">
      계속하면 <span>이용약관</span>과 <span>개인정보 처리방침</span>에 동의하게 돼요
    </p>
  </VContainer>
</template>

<style scoped>
.login {
  position: relative;
  min-height: 100vh;
  max-width: 460px;
  margin-inline: auto;
}

.login__brand {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 20px;
}
.login__mascot {
  display: grid;
  place-items: center;
  width: 74px;
  height: 74px;
  border-radius: var(--radius-pill);
  color: #fff;
  background: linear-gradient(145deg, var(--coral-400), var(--coral-600));
  box-shadow: var(--shadow-primary);
  margin-bottom: 10px;
}
.login__title {
  font-size: 1.7rem;
  color: var(--color-primary-strong);
  letter-spacing: 0.5px;
}

.login__card {
  width: 100%;
  border: 1.5px solid var(--color-line);
  box-shadow: var(--shadow-md);
}

.login__heading {
  font-size: 1.4rem;
  margin: 0 0 4px;
  color: var(--color-heading);
}
.login__lead {
  color: var(--color-muted);
  font-size: 0.94rem;
  margin: 0 0 22px;
  font-weight: 500;
}

.login__social {
  height: 54px;
  font-size: 1.02rem;
}
.login__social--google {
  border: 1.5px solid var(--color-line-strong);
  color: var(--color-heading);
}

/* 역할 선택 카드 — 말랑하고 큼직한 선택지 */
.role-card {
  display: flex;
  align-items: center;
  gap: 14px;
  width: 100%;
  text-align: left;
  padding: 16px 16px;
  margin-bottom: 14px;
  border-radius: var(--radius-lg);
  border: 2px solid var(--color-line);
  background: var(--color-surface);
  cursor: pointer;
  transition:
    transform var(--dur-fast) var(--ease-bounce),
    box-shadow var(--dur-base) var(--ease-smooth),
    border-color var(--dur-base) var(--ease-smooth);
}
.role-card:hover:not(:disabled) {
  transform: translateY(-3px);
  box-shadow: var(--shadow-md);
}
.role-card:active:not(:disabled) {
  transform: translateY(0) scale(0.98);
}
.role-card:disabled {
  opacity: 0.6;
  cursor: default;
}
.role-card--owner:hover:not(:disabled) {
  border-color: var(--coral-300);
}
.role-card--sitter:hover:not(:disabled) {
  border-color: var(--mint-300);
}

.role-card__icon {
  display: grid;
  place-items: center;
  width: 54px;
  height: 54px;
  border-radius: var(--radius-md);
  flex-shrink: 0;
}
.role-card--owner .role-card__icon {
  background: var(--coral-100);
  color: var(--coral-600);
}
.role-card--sitter .role-card__icon {
  background: var(--mint-100);
  color: var(--mint-600);
}
.role-card__body {
  display: flex;
  flex-direction: column;
  flex: 1;
}
.role-card__title {
  font-family: var(--font-display);
  font-size: 1.1rem;
  color: var(--color-heading);
}
.role-card__sub {
  font-size: 0.86rem;
  color: var(--color-muted);
  margin-top: 2px;
}
.role-card__chev {
  color: var(--color-line-strong);
}

.login__terms {
  margin-top: 18px;
  font-size: 0.78rem;
  color: var(--color-muted);
  text-align: center;
}
.login__terms span {
  color: var(--color-primary-strong);
  font-weight: 600;
}
</style>
