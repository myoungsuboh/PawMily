<script setup lang="ts">
// SCREEN-15 돌봄 일정 (route: /care-schedules)
// 1_spack.md 설명: "등록된 돌봄 일정 목록을 표시하고 일정을 추가하는 화면"
// 호출 API: POST /api/v1/careschedules (돌봄 일정 등록)
//   (문서의 호출 API 표는 뒤섞여 있어 화면 설명 기준으로 재배정 — spec-conflicts.md 충돌 A 계열)
//   ⚠️ 스펙에 일정 '목록 조회' API 가 없어(POST 만 존재), 이번 세션에 등록한 일정만 보여준다.
//
// script 정렬: imports → state → 헬퍼 → computed → 로직 (script-setup-vue-sfc-structure 규칙 4)
import { computed, ref } from 'vue'

import { createScheduleApi } from '@/api/scheduleApi'
import { ApiError } from '@/api/client'
import PageHeader from '@/components/PageHeader.vue'
import { useOwnerPets } from '@/composables/usePets'
import { useAuthStore } from '@/stores/authStore'
import type { CareScheduleResult, ScheduleType } from '@/types/schedule'
import { todayLocalStr } from '@/utils/date'

const auth = useAuthStore()
const ownerId = computed(() => auth.userId)
// isError 도 함께 받아 조회 실패를 '펫 없음'으로 오표시하지 않는다 (skeleton-empty-error-states 규칙 1)
const { data: pets, isPending: petsLoading, isError: petsError } = useOwnerPets(ownerId)

const typeOptions: { value: ScheduleType; label: string }[] = [
  { value: 'VACCINATION', label: '예방접종' },
  { value: 'WALK', label: '산책' },
  { value: 'FEEDING', label: '급식' },
  { value: 'GROOMING', label: '미용' },
  { value: 'MEDICATION', label: '투약' },
  { value: 'ETC', label: '기타' },
]
const typeLabel = (t: ScheduleType): string =>
  typeOptions.find((o) => o.value === t)?.label ?? t

// 오늘 이후만 선택 가능 (POL-06) — 로컬 기준 (utils/date)
const todayStr = todayLocalStr()

const form = ref({
  petId: '',
  type: 'VACCINATION' as ScheduleType,
  date: '',
  time: '',
  notificationEnabled: true,
  isRecurring: false,
  repeatEndDate: '',
})

const submitting = ref(false)
const formError = ref<string | null>(null)
// 목록 조회 API 부재 → 세션에 등록한 일정만 누적 표시
const addedSchedules = ref<CareScheduleResult[]>([])

const canSubmit = computed(
  () =>
    !!form.value.petId &&
    !!form.value.date &&
    // 반복 일정이면 종료일 필수 (백엔드도 재검증)
    (!form.value.isRecurring || !!form.value.repeatEndDate),
)

const submit = async (): Promise<void> => {
  if (!auth.userId || !canSubmit.value) return
  formError.value = null
  submitting.value = true
  try {
    const result = await createScheduleApi({
      petId: form.value.petId,
      userId: auth.userId,
      type: form.value.type,
      date: form.value.date,
      time: form.value.time || null,
      notificationEnabled: form.value.notificationEnabled,
      isRecurring: form.value.isRecurring,
      repeatEndDate: form.value.isRecurring ? form.value.repeatEndDate : null,
    })
    addedSchedules.value = [result, ...addedSchedules.value]
    // 폼 초기화(펫·알림 설정은 유지)
    form.value.date = ''
    form.value.time = ''
    form.value.isRecurring = false
    form.value.repeatEndDate = ''
  } catch (e) {
    // 4xx 는 화면에서 인라인 처리 (http-client 규칙 5).
    // 400 INVALID_INPUT(과거 날짜/반복 종료일 오류) 메시지가 그대로 보인다.
    formError.value =
      e instanceof ApiError ? e.message : '일정 등록에 실패했습니다. 잠시 후 다시 시도해 주세요.'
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
        <PageHeader
          icon="mdi-calendar-heart"
          title="돌봄 일정"
          subtitle="예방접종·산책·급식 일정을 챙겨요"
          tone="mint"
        />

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

        <!-- 일정 추가 폼 -->
        <VCard
          variant="outlined"
          class="mb-6"
        >
          <VCardTitle class="text-subtitle-1">
            일정 추가
          </VCardTitle>
          <VCardText>
            <VRow dense>
              <VCol cols="12">
                <VSelect
                  v-model="form.petId"
                  :items="pets ?? []"
                  :loading="petsLoading"
                  item-title="name"
                  item-value="petId"
                  label="펫 선택 *"
                  :no-data-text="
                    petsLoading ? '불러오는 중…' : petsError ? '펫 목록을 불러오지 못했어요' : '등록된 펫이 없어요'
                  "
                />
              </VCol>
              <VCol
                cols="12"
                md="6"
              >
                <VSelect
                  v-model="form.type"
                  :items="typeOptions"
                  item-title="label"
                  item-value="value"
                  label="일정 종류 *"
                />
              </VCol>
              <VCol
                cols="12"
                md="6"
              >
                <VTextField
                  v-model="form.date"
                  type="date"
                  label="날짜 *"
                  :min="todayStr"
                />
              </VCol>
              <VCol
                cols="12"
                md="6"
              >
                <VTextField
                  v-model="form.time"
                  type="time"
                  label="시간"
                />
              </VCol>
              <VCol
                cols="12"
                md="6"
                class="d-flex align-center"
              >
                <VSwitch
                  v-model="form.notificationEnabled"
                  label="알림 받기"
                  color="primary"
                  hide-details
                />
              </VCol>
              <VCol cols="12">
                <VSwitch
                  v-model="form.isRecurring"
                  label="반복 일정"
                  color="primary"
                  hide-details
                />
              </VCol>
              <VCol
                v-if="form.isRecurring"
                cols="12"
                md="6"
              >
                <VTextField
                  v-model="form.repeatEndDate"
                  type="date"
                  label="반복 종료일 *"
                  :min="form.date || todayStr"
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
              일정 등록
            </VBtn>
          </VCardActions>
        </VCard>

        <!-- 이번 세션에 등록한 일정 -->
        <div class="text-subtitle-1 mb-2">
          등록한 일정
        </div>
        <VCard
          v-if="addedSchedules.length === 0"
          variant="tonal"
          class="pa-6 text-center text-medium-emphasis"
        >
          아직 등록한 일정이 없어요. 위에서 새 일정을 추가해 보세요.
        </VCard>
        <VList v-else>
          <VListItem
            v-for="s in addedSchedules"
            :key="s.scheduleId"
            :title="typeLabel(s.type)"
            :subtitle="s.date"
          >
            <template #prepend>
              <VIcon icon="mdi-calendar-check-outline" />
            </template>
          </VListItem>
        </VList>
      </VCol>
    </VRow>
  </VContainer>
</template>

<style scoped></style>
