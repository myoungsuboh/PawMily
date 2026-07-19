<script setup lang="ts">
// SCREEN-13 돌봄 신청 (route: /carebookings/apply?sitterId=...)
// 1_spack.md 설명: "돌봄 유형, 날짜, 시간, 요청사항을 입력하는 폼 화면"
// 호출 API: POST /api/v1/carebookings (돌봄 신청)
//   (문서의 호출 API 표는 뒤섞여 있어 화면 설명 기준으로 재배정 — spec-conflicts.md 충돌 A 계열)
//   sitterId 는 시터 프로필에서 넘어온 쿼리 파라미터로 받는다.
//
// script 정렬: imports → state → 헬퍼 → computed → 로직 (script-setup-vue-sfc-structure 규칙 4)
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'

import { createBookingApi } from '@/api/bookingApi'
import { ApiError } from '@/api/client'
import { useOwnerPets } from '@/composables/usePets'
import { useAuthStore } from '@/stores/authStore'
import type { CareType } from '@/types/booking'
import { todayLocalStr } from '@/utils/date'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const sitterId = computed(() => (route.query.sitterId as string | undefined) ?? '')
const sitterName = computed(() => (route.query.sitterName as string | undefined) ?? '')

const ownerId = computed(() => auth.userId)
// isError 도 함께 받아 조회 실패를 '펫 없음'으로 오표시하지 않는다 (skeleton-empty-error-states 규칙 1)
const { data: pets, isPending: petsLoading, isError: petsError } = useOwnerPets(ownerId)

const careTypeOptions: { value: CareType; label: string }[] = [
  { value: 'BOARDING', label: '위탁 돌봄 (맡기기)' },
  { value: 'VISITING', label: '방문 돌봄' },
]

// 오늘 이후만 (과거 예약 방지) — 로컬 기준 (utils/date)
const todayStr = todayLocalStr()

const form = ref({
  petId: '',
  careType: 'BOARDING' as CareType,
  startDate: '',
  endDate: '',
  startTime: '',
  endTime: '',
  requests: '',
})

const submitting = ref(false)
const formError = ref<string | null>(null)

// 방문 돌봄이면 시작·종료 시간 필수 (백엔드도 재검증)
const isVisiting = computed(() => form.value.careType === 'VISITING')

const canSubmit = computed(
  () =>
    !!sitterId.value &&
    !!form.value.petId &&
    !!form.value.startDate &&
    !!form.value.endDate &&
    form.value.startDate <= form.value.endDate &&
    (!isVisiting.value || (!!form.value.startTime && !!form.value.endTime)),
)

const submit = async (): Promise<void> => {
  if (!auth.userId || !canSubmit.value) return
  formError.value = null
  submitting.value = true
  try {
    const result = await createBookingApi({
      ownerId: auth.userId,
      sitterId: sitterId.value,
      petId: form.value.petId,
      careType: form.value.careType,
      startDate: form.value.startDate,
      endDate: form.value.endDate,
      startTime: isVisiting.value ? form.value.startTime : null,
      endTime: isVisiting.value ? form.value.endTime : null,
      requests: form.value.requests.trim() || null,
    })
    // 신청 완료 → 돌봄 상세로 이동 (결제 화면 /payment 은 Phase 10 범위)
    router.push({
      name: 'carebooking-detail',
      params: { bookingId: result.bookingId },
      query: { status: result.status },
    })
  } catch (e) {
    // 4xx 는 화면 인라인 처리 (http-client 규칙 5): 404 SITTER_NOT_FOUND / 409 SITTER_UNAVAILABLE 등
    formError.value =
      e instanceof ApiError ? e.message : '돌봄 신청에 실패했습니다. 잠시 후 다시 시도해 주세요.'
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <VContainer class="pa-4">
    <VRow>
      <VCol
        cols="12"
        md="8"
        class="mx-auto"
      >
        <h1 class="text-h6 font-weight-bold mb-1">
          돌봄 신청
        </h1>
        <div
          v-if="sitterName"
          class="text-body-2 text-medium-emphasis mb-4"
        >
          {{ sitterName }} 시터에게 돌봄을 신청합니다.
        </div>

        <!-- 시터 미지정: 잘못된 진입 방지 -->
        <VAlert
          v-if="!sitterId"
          type="warning"
          variant="tonal"
          class="mb-4"
        >
          시터 정보가 없습니다. 시터 프로필에서 '돌봄 신청'을 눌러 주세요.
        </VAlert>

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
            <VRow dense>
              <VCol cols="12">
                <VSelect
                  v-model="form.petId"
                  :items="pets ?? []"
                  :loading="petsLoading"
                  item-title="name"
                  item-value="petId"
                  label="돌봄 받을 펫 *"
                  :no-data-text="
                    petsLoading ? '불러오는 중…' : petsError ? '펫 목록을 불러오지 못했어요' : '등록된 펫이 없어요'
                  "
                />
              </VCol>
              <VCol cols="12">
                <VSelect
                  v-model="form.careType"
                  :items="careTypeOptions"
                  item-title="label"
                  item-value="value"
                  label="돌봄 유형 *"
                />
              </VCol>
              <VCol
                cols="12"
                md="6"
              >
                <VTextField
                  v-model="form.startDate"
                  type="date"
                  label="시작 날짜 *"
                  :min="todayStr"
                />
              </VCol>
              <VCol
                cols="12"
                md="6"
              >
                <VTextField
                  v-model="form.endDate"
                  type="date"
                  label="종료 날짜 *"
                  :min="form.startDate || todayStr"
                />
              </VCol>
              <template v-if="isVisiting">
                <VCol
                  cols="12"
                  md="6"
                >
                  <VTextField
                    v-model="form.startTime"
                    type="time"
                    label="방문 시작 시간 *"
                  />
                </VCol>
                <VCol
                  cols="12"
                  md="6"
                >
                  <VTextField
                    v-model="form.endTime"
                    type="time"
                    label="방문 종료 시간 *"
                  />
                </VCol>
              </template>
              <VCol cols="12">
                <VTextarea
                  v-model="form.requests"
                  label="요청사항"
                  rows="3"
                  counter="500"
                  maxlength="500"
                  placeholder="예: 간식 많이 주세요"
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
              돌봄 신청하기
            </VBtn>
          </VCardActions>
        </VCard>
      </VCol>
    </VRow>
  </VContainer>
</template>

<style scoped></style>
