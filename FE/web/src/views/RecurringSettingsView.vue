<script setup lang="ts">
// SCREEN-16 정기 돌봄 설정 (route: /recurring-carebookings/settings?sitterId=...)
// 1_spack.md 설명: "반복 요일, 기간, 시간 설정 및 결제 수단 등록을 위한 화면"
// 호출 API: POST /api/v1/recurring-carebookings (화면설명 기준 재배정, 충돌 A-2)
//
// script 정렬: imports → state → 헬퍼 → computed → 로직 (script-setup-vue-sfc-structure 규칙 4)
import { computed, ref } from 'vue'
import { useRoute } from 'vue-router'

import { ApiError } from '@/api/client'
import PageHeader from '@/components/PageHeader.vue'
import { createRecurringApi } from '@/api/recurringApi'
import { useOwnerPets } from '@/composables/usePets'
import { useAuthStore } from '@/stores/authStore'
import type { CareType } from '@/types/booking'
import type { DayOfWeek, RecurringStatus } from '@/types/recurring'
import { todayLocalStr } from '@/utils/date'

const route = useRoute()
const auth = useAuthStore()

const sitterId = computed(() => (route.query.sitterId as string | undefined) ?? '')
const sitterName = computed(() => (route.query.sitterName as string | undefined) ?? '')

const ownerId = computed(() => auth.userId)
const { data: pets, isPending: petsLoading, isError: petsError } = useOwnerPets(ownerId)

const careTypeOptions: { value: CareType; label: string }[] = [
  { value: 'BOARDING', label: '위탁 돌봄 (맡기기)' },
  { value: 'VISITING', label: '방문 돌봄' },
]

const dayOptions: { value: DayOfWeek; label: string }[] = [
  { value: 'MONDAY', label: '월' },
  { value: 'TUESDAY', label: '화' },
  { value: 'WEDNESDAY', label: '수' },
  { value: 'THURSDAY', label: '목' },
  { value: 'FRIDAY', label: '금' },
  { value: 'SATURDAY', label: '토' },
  { value: 'SUNDAY', label: '일' },
]

const todayStr = todayLocalStr()

const form = ref({
  petId: '',
  careType: 'VISITING' as CareType,
  repeatDays: [] as DayOfWeek[],
  startTime: '',
  endTime: '',
  startDate: '',
  endDate: '',
  // 결제 수단 연동은 Phase 10(결제 서비스). 지금은 식별자만 보관하므로 개발용 기본값을 둔다.
  paymentMethodId: 'pm_dev_placeholder',
})

const submitting = ref(false)
const formError = ref<string | null>(null)
const createdStatus = ref<RecurringStatus | null>(null)

const toggleDay = (d: DayOfWeek): void => {
  const i = form.value.repeatDays.indexOf(d)
  if (i >= 0) form.value.repeatDays.splice(i, 1)
  else form.value.repeatDays.push(d)
}

const canSubmit = computed(
  () =>
    !!sitterId.value &&
    !!form.value.petId &&
    form.value.repeatDays.length > 0 &&
    !!form.value.startTime &&
    !!form.value.endTime &&
    form.value.startTime < form.value.endTime &&
    !!form.value.startDate &&
    (!form.value.endDate || form.value.startDate <= form.value.endDate) &&
    !!form.value.paymentMethodId,
)

const submit = async (): Promise<void> => {
  if (!auth.userId || !canSubmit.value) return
  formError.value = null
  submitting.value = true
  try {
    const result = await createRecurringApi({
      ownerId: auth.userId,
      sitterId: sitterId.value,
      petId: form.value.petId,
      careType: form.value.careType,
      repeatDays: form.value.repeatDays,
      startTime: form.value.startTime,
      endTime: form.value.endTime,
      startDate: form.value.startDate,
      endDate: form.value.endDate || null,
      paymentMethodId: form.value.paymentMethodId,
    })
    createdStatus.value = result.status
  } catch (e) {
    // 4xx 인라인 처리: 400 INVALID_SCHEDULE · 404 SITTER_NOT_FOUND
    formError.value =
      e instanceof ApiError ? e.message : '정기 돌봄 신청에 실패했습니다. 잠시 후 다시 시도해 주세요.'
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
          icon="mdi-calendar-sync"
          title="정기 돌봄 설정"
          :subtitle="sitterName ? `${sitterName} 시터와 매주 반복 돌봄` : '매주 반복되는 돌봄을 설정해요'"
          tone="mint"
        />

        <VAlert
          v-if="!sitterId"
          type="warning"
          variant="tonal"
          class="mb-4"
        >
          시터 정보가 없습니다. 시터 프로필에서 '정기 돌봄'을 눌러 주세요.
        </VAlert>

        <!-- 신청 완료 -->
        <VCard
          v-if="createdStatus"
          variant="tonal"
          class="pa-8 text-center"
        >
          <div class="state-badge state-badge--mint mb-4">
            <VIcon
              icon="mdi-calendar-sync"
              size="46"
            />
          </div>
          <div class="text-h6 mb-2">
            정기 돌봄이 신청되었어요 🐾
          </div>
          <div class="text-body-2 text-medium-emphasis">
            매주 선택하신 요일에 돌봄이 반복됩니다.
          </div>
          <VChip
            color="success"
            class="mt-4"
          >
            상태: {{ createdStatus }}
          </VChip>
        </VCard>

        <!-- 설정 폼 -->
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

                <VCol cols="12">
                  <div class="text-caption text-medium-emphasis mb-1">
                    반복 요일 *
                  </div>
                  <div class="d-flex flex-wrap ga-2">
                    <VChip
                      v-for="d in dayOptions"
                      :key="d.value"
                      :color="form.repeatDays.includes(d.value) ? 'primary' : undefined"
                      :variant="form.repeatDays.includes(d.value) ? 'flat' : 'outlined'"
                      @click="toggleDay(d.value)"
                    >
                      {{ d.label }}
                    </VChip>
                  </div>
                </VCol>

                <VCol
                  cols="12"
                  md="6"
                >
                  <VTextField
                    v-model="form.startTime"
                    type="time"
                    label="돌봄 시작 시간 *"
                  />
                </VCol>
                <VCol
                  cols="12"
                  md="6"
                >
                  <VTextField
                    v-model="form.endTime"
                    type="time"
                    label="돌봄 종료 시간 *"
                  />
                </VCol>

                <VCol
                  cols="12"
                  md="6"
                >
                  <VTextField
                    v-model="form.startDate"
                    type="date"
                    label="시작일 *"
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
                    label="종료일 (선택)"
                    :min="form.startDate || todayStr"
                  />
                </VCol>

                <VCol cols="12">
                  <VTextField
                    v-model="form.paymentMethodId"
                    label="결제 수단 ID *"
                    hint="정기 결제 연동은 이후 단계에서 제공됩니다 (지금은 식별자만 저장)"
                    persistent-hint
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
                정기 돌봄 신청
              </VBtn>
            </VCardActions>
          </VCard>
        </template>
      </VCol>
    </VRow>
  </VContainer>
</template>

<style scoped></style>
