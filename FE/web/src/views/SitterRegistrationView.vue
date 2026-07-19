<script setup lang="ts">
// SCREEN-08 시터 등록 및 심사 (route: /sitter/registration)
// 1_spack.md 설명: "시터 정보 입력 폼과 심사 대기 상태를 표시하는 화면"
// 호출 API: API-18 POST /sitters/registrations (심사 상태 변경 API-19 는 운영팀 전용이라 화면 미노출)
//   (문서의 호출 API 목록은 뒤섞여 있어 화면 설명 기준으로 재배정 — spec-conflicts.md 충돌 A-2)
//
// script 정렬: imports → state → 헬퍼 → computed → 라이프사이클
// (skills/frontEnd/script-setup-vue-sfc-structure.md 규칙 4)
import { computed, onBeforeUnmount, ref } from 'vue'

import { ApiError } from '@/api/client'
import PageHeader from '@/components/PageHeader.vue'
import { registerSitterApi, type SitterRegistrationStatus } from '@/api/sitterRegistrationApi'
import { useAuthStore } from '@/stores/authStore'

const auth = useAuthStore()

const petTypeOptions = ['강아지', '고양이', '기타']

// 폼 입력
const form = ref({
  name: '',
  experience: '',
  careStyle: '',
  availablePetTypes: [] as string[],
  location: '',
})

const submitting = ref(false)
const formError = ref<string | null>(null)
// 등록 완료 후 심사 대기 상태 (화면 설명의 "심사 대기 상태를 표시")
const registeredStatus = ref<SitterRegistrationStatus | null>(null)

// 숨긴 파일 입력을 버튼으로 여는 템플릿 ref
const fileInput = ref<HTMLInputElement | null>(null)
const openFilePicker = (): void => fileInput.value?.click()

// ── 프로필 사진 (skills/frontEnd/file.size-file-upload.md) ──
// ⚠️ 설계에 파일 저장 엔드포인트가 없어 이 사진은 미리보기 전용이며 서버에 전송되지 않는다
//    (_workspace/spec-conflicts.md 충돌 P). 스킬의 클라이언트 검증은 그대로 적용한다.
const MAX_IMAGE_BYTES = 5 * 1024 * 1024 // 5MB
const ALLOWED_TYPES = ['image/jpeg', 'image/png', 'image/webp']
const imagePreviewUrl = ref<string | null>(null)
const imageError = ref<string | null>(null)

const revokePreview = (): void => {
  if (imagePreviewUrl.value) {
    URL.revokeObjectURL(imagePreviewUrl.value)
    imagePreviewUrl.value = null
  }
}

// 규칙 1: 업로드 전 클라이언트에서 용량·확장자 검증 / 규칙 2: 선택 직후 즉시 피드백
const onImageSelected = (event: Event): void => {
  imageError.value = null
  const input = event.target as HTMLInputElement
  const file = input.files?.[0]
  if (!file) return

  if (!ALLOWED_TYPES.includes(file.type)) {
    imageError.value = 'JPG, PNG, WEBP 형식만 올릴 수 있어요.'
    input.value = ''
    return
  }
  if (file.size > MAX_IMAGE_BYTES) {
    imageError.value = '이미지는 5MB 이하만 올릴 수 있어요.'
    input.value = ''
    return
  }
  revokePreview()
  imagePreviewUrl.value = URL.createObjectURL(file)
}

const canSubmit = computed(
  () =>
    form.value.name.trim().length > 0 &&
    form.value.experience.trim().length > 0 &&
    form.value.availablePetTypes.length > 0 &&
    form.value.location.trim().length > 0,
)

const submit = async (): Promise<void> => {
  if (!auth.userId || !canSubmit.value) return
  formError.value = null
  submitting.value = true
  try {
    const result = await registerSitterApi({
      userId: auth.userId,
      name: form.value.name.trim(),
      experience: form.value.experience.trim(),
      careStyle: form.value.careStyle.trim() || null,
      availablePetTypes: form.value.availablePetTypes,
      location: form.value.location.trim(),
    })
    registeredStatus.value = result.status
  } catch (e) {
    // 4xx 는 이 화면이 인라인 처리 (http-client 규칙 5).
    // 409 ALREADY_REGISTERED "이미 시터로 등록되었거나 심사 중입니다" 가 그대로 보인다.
    formError.value = e instanceof ApiError ? e.message : '등록에 실패했습니다. 잠시 후 다시 시도해 주세요.'
  } finally {
    submitting.value = false
  }
}

onBeforeUnmount(revokePreview)
</script>

<template>
  <VContainer class="pa-4">
    <VRow>
      <VCol
        cols="12"
        md="8"
        class="mx-auto"
      >
        <PageHeader
          icon="mdi-hand-heart"
          title="시터 등록"
          subtitle="펫을 돌보고 수입을 얻어요"
          tone="mint"
        />

        <!-- 등록 완료: 심사 대기 상태 표시 (화면 설명) -->
        <VCard
          v-if="registeredStatus"
          variant="tonal"
          class="pa-8 text-center"
        >
          <div class="state-badge state-badge--butter mb-4">
            <VIcon
              icon="mdi-clock-check-outline"
              size="46"
            />
          </div>
          <div class="text-h6 mb-2">
            심사 대기 중이에요 🐾
          </div>
          <div class="text-body-2 text-medium-emphasis">
            운영팀이 확인한 뒤 승인해 드려요. 승인되면 보호자에게 검색으로 노출됩니다.
          </div>
          <VChip
            color="warning"
            class="mt-4"
          >
            상태: {{ registeredStatus }}
          </VChip>
        </VCard>

        <!-- 등록 폼 -->
        <template v-else>
          <VAlert
            v-if="formError"
            type="error"
            variant="tonal"
            class="mb-4"
            closable
            @click:close="formError = null"
          >
            {{ formError }}
          </VAlert>

          <VCard variant="outlined">
            <VCardText>
              <!-- 프로필 사진 (미리보기 전용 — 충돌 P) -->
              <div class="text-center mb-4">
                <VAvatar
                  size="96"
                  class="mb-2 reg-photo"
                >
                  <VImg
                    v-if="imagePreviewUrl"
                    :src="imagePreviewUrl"
                  />
                  <VIcon
                    v-else
                    icon="mdi-camera-plus-outline"
                    size="40"
                  />
                </VAvatar>
                <div>
                  <VBtn
                    variant="text"
                    size="small"
                    prepend-icon="mdi-image-outline"
                    @click="openFilePicker"
                  >
                    프로필 사진 선택
                  </VBtn>
                  <input
                    ref="fileInput"
                    type="file"
                    accept="image/jpeg,image/png,image/webp"
                    hidden
                    @change="onImageSelected"
                  >
                </div>
                <div class="text-caption text-medium-emphasis">
                  JPG·PNG·WEBP, 5MB 이하 (미리보기 전용)
                </div>
                <VAlert
                  v-if="imageError"
                  type="warning"
                  variant="tonal"
                  density="compact"
                  class="mt-2 text-caption"
                >
                  {{ imageError }}
                </VAlert>
              </div>

              <VRow dense>
                <VCol
                  cols="12"
                  md="6"
                >
                  <VTextField
                    v-model="form.name"
                    label="시터 이름 *"
                    counter="50"
                    maxlength="50"
                  />
                </VCol>
                <VCol
                  cols="12"
                  md="6"
                >
                  <VTextField
                    v-model="form.location"
                    label="활동 지역 *"
                    placeholder="예: 서울 강남구"
                    counter="100"
                    maxlength="100"
                  />
                </VCol>
                <VCol
                  cols="12"
                  md="12"
                >
                  <VTextField
                    v-model="form.experience"
                    label="경력 *"
                    placeholder="예: 3년 경력, 반려견 행동교정 수료"
                    counter="255"
                    maxlength="255"
                  />
                </VCol>
                <VCol
                  cols="12"
                  md="12"
                >
                  <VSelect
                    v-model="form.availablePetTypes"
                    :items="petTypeOptions"
                    label="돌봄 가능한 동물 *"
                    multiple
                    chips
                  />
                </VCol>
                <VCol
                  cols="12"
                  md="12"
                >
                  <VTextarea
                    v-model="form.careStyle"
                    label="돌봄 스타일"
                    rows="3"
                    counter="500"
                    maxlength="500"
                    placeholder="어떻게 돌보는지 소개해 주세요"
                  />
                </VCol>
              </VRow>
            </VCardText>
            <VCardActions>
              <VSpacer />
              <VBtn
                color="primary"
                :disabled="!canSubmit"
                :loading="submitting"
                @click="submit"
              >
                심사 신청
              </VBtn>
            </VCardActions>
          </VCard>
        </template>
      </VCol>
    </VRow>
  </VContainer>
</template>

<style scoped>
/* 프로필 사진 자리 — 말랑한 코랄 파스텔 (미리보기 전용) */
.reg-photo {
  background: var(--coral-100);
  color: var(--coral-600);
}
</style>
