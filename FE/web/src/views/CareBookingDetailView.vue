<script setup lang="ts">
// SCREEN-14 돌봄 상세 (route: /carebookings/:bookingId/detail)
// 1_spack.md 설명: "돌봄 타임라인, 일지 작성, 체크인/아웃, 분쟁 접수 기능 등을 표시하는 화면"
// 호출 API (Phase 6~):
//   - GET  /api/v1/carebookings/{bookingId}/timeline (타임라인 조회)
//   - PATCH /api/v1/carebookings/{bookingId}/accept   (시터의 돌봄 수락)
//   - POST /api/v1/carebookings/{bookingId}/dailylogs (시터의 돌봄일지 작성 — Phase 8)
//   체크인/아웃·산책·분쟁 등 나머지 기능은 Phase 9~11 에서 이 화면에 더해진다.
//
// script 정렬: imports → state → 헬퍼 → computed → 로직 (script-setup-vue-sfc-structure 규칙 4)
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'

import { acceptBookingApi } from '@/api/bookingApi'
import { ApiError } from '@/api/client'
import { createDailyLogApi } from '@/api/dailyLogApi'
import { useTimeline } from '@/composables/useTimeline'
import { useAuthStore } from '@/stores/authStore'
import type { BookingStatus } from '@/types/booking'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const bookingId = computed(() => route.params.bookingId as string)
// 진입 시 넘겨받은 상태(있으면). 목록/신청 화면에서 전달된다.
// 예약 상태 조회 전용 API 가 없어 URL 쿼리를 소스로 쓴다. 아래 watch 로 재진입/새로고침 동기화.
const currentStatus = ref<BookingStatus | null>(
  (route.query.status as BookingStatus | undefined) ?? null,
)

// 라우트 쿼리(status)가 바뀌면 동기화한다 — 같은 컴포넌트를 재사용하는 detail→detail 재진입이나
// 수락 후 router.replace 로 쿼리를 갱신했을 때 상태 칩/수락 버튼이 stale 해지지 않도록.
watch(
  () => route.query.status,
  (s) => {
    currentStatus.value = (s as BookingStatus | undefined) ?? null
  },
)

const enabled = computed(() => !!bookingId.value)
const { data: events, isPending, isError, refetch } = useTimeline(bookingId, enabled)

const accepting = ref(false)
const actionError = ref<string | null>(null)

// 타임라인 이벤트 아이콘/라벨
const eventMeta = (type: string): { icon: string; label: string } => {
  switch (type) {
    case 'CHECKIN':
      return { icon: 'mdi-login-variant', label: '체크인' }
    case 'CHECKOUT':
      return { icon: 'mdi-logout-variant', label: '체크아웃' }
    case 'DAILY_LOG':
      return { icon: 'mdi-notebook-outline', label: '돌봄일지' }
    default:
      return { icon: 'mdi-timeline-outline', label: type }
  }
}

const statusColor = (s: BookingStatus | null): string => {
  switch (s) {
    case 'PENDING':
      return 'warning'
    case 'ACCEPTED':
      return 'success'
    case 'REJECTED':
    case 'CANCELLED':
    case 'DISPUTED':
      return 'error'
    default:
      return 'default'
  }
}

// 시터가 PENDING 상태의 돌봄을 볼 때만 수락 버튼 노출 (서버가 소유권·상태 재검증)
const canAccept = computed(
  () => auth.isSitter && currentStatus.value === 'PENDING',
)

// 사전 미팅은 '돌봄 확정 전'(PENDING) 단계에서 보호자가 요청한다.
const canRequestPreMeeting = computed(
  () => auth.isOwner && currentStatus.value === 'PENDING',
)

const goToPreMeeting = (): void => {
  router.push({ name: 'carebooking-premeeting', params: { bookingId: bookingId.value } })
}

const accept = async (): Promise<void> => {
  if (accepting.value) return // 재진입 방지 (중복 수락 요청 차단)
  actionError.value = null
  accepting.value = true
  try {
    const result = await acceptBookingApi(bookingId.value)
    currentStatus.value = result.status
    // 새로고침 시 URL 의 stale ?status=PENDING 로 되돌아가 수락 카드가 재노출되지 않도록
    // 쿼리도 확정 상태로 갱신한다 (history 를 늘리지 않도록 replace).
    router.replace({ query: { ...route.query, status: result.status } })
    await refetch()
  } catch (e) {
    // 4xx 인라인 처리: 400 INVALID_STATUS / 403 FORBIDDEN_ACCESS / 404 BOOKING_NOT_FOUND
    actionError.value =
      e instanceof ApiError ? e.message : '돌봄 수락에 실패했습니다. 잠시 후 다시 시도해 주세요.'
  } finally {
    accepting.value = false
  }
}

// ── 돌봄일지 작성 (시터 전용) ──
// 담당 시터만 작성 가능(서버가 소유권 재검증). 작성하면 타임라인에 DAILY_LOG 로 나타난다.
//
// 사진: 설계에 파일 저장 엔드포인트가 없어(충돌 P) 파일 업로드 대신 '이미지 URL'(호스팅된 주소)을
// 받는다. 미리보기용 파일 피커는 두지 않는다 — 선택해도 서버로 못 올라가 조용히 사라지는 함정이라
// 오히려 사진이 전달됐다고 오해하게 만들기 때문(어드버서리얼 리뷰 확정). file.size-file-upload
// 스킬의 클라이언트 검증은 실제 업로드 경로가 생기는 시점(저장소 도입 후)에 적용한다.
const canWriteLog = computed(() => auth.isSitter)

const logForm = ref({ memo: '', imageUrl: '' })
const logSubmitting = ref(false)
const logError = ref<string | null>(null)

const canSubmitLog = computed(() => logForm.value.memo.trim().length > 0)

const submitLog = async (): Promise<void> => {
  if (logSubmitting.value || !canSubmitLog.value) return // 재진입 방지
  logError.value = null
  logSubmitting.value = true
  try {
    await createDailyLogApi(bookingId.value, {
      memo: logForm.value.memo.trim(),
      imageUrl: logForm.value.imageUrl.trim() || null,
    })
    // 폼 비우고 타임라인 갱신 → 방금 작성한 일지가 DAILY_LOG 로 표시된다.
    logForm.value.memo = ''
    logForm.value.imageUrl = ''
    await refetch()
  } catch (e) {
    // 4xx 인라인 처리: 400 INVALID_INPUT / 403 FORBIDDEN_ACCESS / 404 BOOKING_NOT_FOUND
    logError.value =
      e instanceof ApiError ? e.message : '돌봄일지 작성에 실패했습니다. 잠시 후 다시 시도해 주세요.'
  } finally {
    logSubmitting.value = false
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
        <div class="d-flex align-center justify-space-between mb-4">
          <h1 class="text-h6 font-weight-bold">
            돌봄 상세
          </h1>
          <VChip
            v-if="currentStatus"
            :color="statusColor(currentStatus)"
            variant="flat"
          >
            {{ currentStatus }}
          </VChip>
        </div>

        <!-- 시터 수락 액션 -->
        <VAlert
          v-if="actionError"
          type="error"
          variant="tonal"
          class="mb-4"
          closable
          @click:close="actionError = null"
        >
          {{ actionError }}
        </VAlert>

        <VCard
          v-if="canAccept"
          variant="tonal"
          color="primary"
          class="mb-6"
        >
          <VCardText class="d-flex align-center justify-space-between flex-wrap ga-2">
            <span>새로운 돌봄 신청이 도착했어요. 수락하면 매칭이 확정됩니다.</span>
            <VBtn
              color="primary"
              :loading="accepting"
              @click="accept"
            >
              수락하기
            </VBtn>
          </VCardText>
        </VCard>

        <!-- 보호자: 확정 전 사전 미팅 요청 -->
        <VCard
          v-if="canRequestPreMeeting"
          variant="tonal"
          class="mb-6"
        >
          <VCardText class="d-flex align-center justify-space-between flex-wrap ga-2">
            <span>확정 전에 시터와 미리 만나보는 사전 미팅을 요청할 수 있어요.</span>
            <VBtn
              variant="flat"
              color="primary"
              prepend-icon="mdi-calendar-clock"
              @click="goToPreMeeting"
            >
              사전 미팅 예약
            </VBtn>
          </VCardText>
        </VCard>

        <!-- 시터: 돌봄일지 작성 -->
        <VCard
          v-if="canWriteLog"
          variant="outlined"
          class="mb-6"
        >
          <VCardTitle class="text-subtitle-1">
            돌봄일지 작성
          </VCardTitle>
          <VCardText>
            <VAlert
              v-if="logError"
              type="error"
              variant="tonal"
              density="compact"
              class="mb-3"
              closable
              @click:close="logError = null"
            >
              {{ logError }}
            </VAlert>

            <VTextarea
              v-model="logForm.memo"
              label="메모 *"
              rows="3"
              counter="500"
              maxlength="500"
              placeholder="오늘 아이와 어떻게 지냈는지 남겨주세요"
            />

            <!-- 사진: 파일 저장소가 없어(충돌 P) 호스팅된 이미지 URL 로 첨부한다 -->
            <VTextField
              v-model="logForm.imageUrl"
              label="사진 URL (선택)"
              prepend-inner-icon="mdi-image-outline"
              placeholder="https://…"
              hint="보호자에게 보여줄 펫 사진의 웹 주소"
              persistent-hint
            />
          </VCardText>
          <VCardActions>
            <VSpacer />
            <VBtn
              color="primary"
              :disabled="!canSubmitLog || logSubmitting"
              :loading="logSubmitting"
              @click="submitLog"
            >
              일지 등록
            </VBtn>
          </VCardActions>
        </VCard>

        <!-- 타임라인 -->
        <div class="text-subtitle-1 mb-2">
          돌봄 타임라인
        </div>

        <VCard
          v-if="isPending"
          variant="outlined"
          class="pa-6 text-center"
        >
          <VProgressCircular
            indeterminate
            color="primary"
          />
        </VCard>

        <VAlert
          v-else-if="isError"
          type="error"
          variant="tonal"
        >
          타임라인을 불러오지 못했습니다.
        </VAlert>

        <VCard
          v-else-if="!events || events.length === 0"
          variant="tonal"
          class="pa-6 text-center text-medium-emphasis"
        >
          아직 기록이 없어요. 돌봄이 시작되면 체크인·일지·체크아웃이 여기에 표시됩니다.
        </VCard>

        <VTimeline
          v-else
          side="end"
          density="compact"
        >
          <VTimelineItem
            v-for="(ev, idx) in events"
            :key="idx"
            :dot-color="statusColor(currentStatus)"
            size="small"
          >
            <template #icon>
              <VIcon :icon="eventMeta(ev.type).icon" />
            </template>
            <div class="font-weight-medium">
              {{ eventMeta(ev.type).label }}
            </div>
            <div class="text-caption text-medium-emphasis">
              {{ ev.timestamp }}
            </div>
            <div
              v-if="ev.memo"
              class="text-body-2 mt-1"
            >
              {{ ev.memo }}
            </div>
            <VImg
              v-if="ev.imageUrl"
              :src="ev.imageUrl"
              max-width="200"
              class="mt-2 rounded"
            />
          </VTimelineItem>
        </VTimeline>
      </VCol>
    </VRow>
  </VContainer>
</template>

<style scoped></style>
