<script setup lang="ts">
// SCREEN-05 사전 미팅 예약 (route: /carebookings/:bookingId/premeeting)
// 1_spack.md 설명: "돌봄 신청 완료 후 사전 미팅을 요청하고 예약하는 화면"
// 호출 API: POST /api/v1/carebookings/{bookingId}/premeetings (화면설명 기준 재배정, 충돌 A-2)
//
// script 정렬: imports → state → 헬퍼 → computed → 로직 (script-setup-vue-sfc-structure 규칙 4)
import { computed, ref } from 'vue'
import { useRoute } from 'vue-router'

import { ApiError } from '@/api/client'
import PageHeader from '@/components/PageHeader.vue'
import { createPreMeetingApi } from '@/api/premeetingApi'
import type { PreMeetingStatus } from '@/types/premeeting'

const route = useRoute()
const bookingId = computed(() => route.params.bookingId as string)

// datetime-local 입력값(로컬 시각) — 제출 시 UTC ISO 로 변환한다.
const localDateTime = ref('')
const submitting = ref(false)
const formError = ref<string | null>(null)
const requestedStatus = ref<PreMeetingStatus | null>(null)

// 로컬 기준 현재 이후만 선택 (min 속성용). 서버가 미래 여부를 최종 검증한다.
const nowLocalMin = (() => {
  const d = new Date()
  const pad = (n: number) => `${n}`.padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}`
})()

const canSubmit = computed(() => !!localDateTime.value)

const submit = async (): Promise<void> => {
  if (!canSubmit.value) return
  formError.value = null
  submitting.value = true
  try {
    // datetime-local → UTC ISO (스펙: scheduledTime 은 UTC)
    const scheduledTime = new Date(localDateTime.value).toISOString()
    const result = await createPreMeetingApi(bookingId.value, { scheduledTime })
    requestedStatus.value = result.status
  } catch (e) {
    // 4xx 인라인 처리: 400 INVALID_MEETING_TIME(과거/이미 확정) · 403 · 404
    formError.value =
      e instanceof ApiError ? e.message : '사전 미팅 예약에 실패했습니다. 잠시 후 다시 시도해 주세요.'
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
          icon="mdi-calendar-clock"
          title="사전 미팅 예약"
          subtitle="확정 전, 시터와 미리 만나보는 산책 미팅"
          tone="mint"
        />

        <!-- 요청 완료 -->
        <VCard
          v-if="requestedStatus"
          variant="tonal"
          class="pa-8 text-center"
        >
          <div class="state-badge state-badge--mint mb-4">
            <VIcon
              icon="mdi-calendar-heart"
              size="46"
            />
          </div>
          <div class="text-h6 mb-2">
            미팅 요청을 보냈어요 🐾
          </div>
          <div class="text-body-2 text-medium-emphasis">
            시터가 수락하면 미팅이 확정됩니다.
          </div>
          <VChip
            color="warning"
            class="mt-4"
          >
            상태: {{ requestedStatus }}
          </VChip>
        </VCard>

        <!-- 요청 폼 -->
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
              <VTextField
                v-model="localDateTime"
                type="datetime-local"
                label="미팅 예정 시각 *"
                :min="nowLocalMin"
                hint="현지 시각으로 입력하면 됩니다"
                persistent-hint
              />
            </VCardText>
            <VCardActions>
              <VSpacer />
              <VBtn
                color="primary"
                :disabled="!canSubmit"
                :loading="submitting"
                @click="submit"
              >
                미팅 요청하기
              </VBtn>
            </VCardActions>
          </VCard>
        </template>
      </VCol>
    </VRow>
  </VContainer>
</template>

<style scoped></style>
