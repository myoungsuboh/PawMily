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
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'

import { acceptBookingApi } from '@/api/bookingApi'
import {
  checkinApi,
  checkoutApi,
  getWalkApi,
  walkEndApi,
  walkStartApi,
} from '@/api/careProgressApi'
import { ApiError } from '@/api/client'
import { createDailyLogApi } from '@/api/dailyLogApi'
import PageHeader from '@/components/PageHeader.vue'
import { useTimeline } from '@/composables/useTimeline'
import { useAuthStore } from '@/stores/authStore'
import type { BookingStatus } from '@/types/booking'
import type { WalkPathPoint, WalkResult } from '@/types/walk'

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

// ── 체크인/체크아웃 (시터 전용) ── 결과는 타임라인에 CHECKIN/CHECKOUT 로 나타난다.
const progressBusy = ref(false)
const progressError = ref<string | null>(null)

const doCheck = async (kind: 'checkin' | 'checkout'): Promise<void> => {
  if (progressBusy.value) return
  progressError.value = null
  progressBusy.value = true
  try {
    if (kind === 'checkin') await checkinApi(bookingId.value)
    else await checkoutApi(bookingId.value)
    await refetch()
  } catch (e) {
    // 400 ALREADY_CHECKED_IN/NO_CHECKIN_RECORD, 409 ALREADY_CHECKED_OUT, 403, 404
    progressError.value =
      e instanceof ApiError ? e.message : '처리에 실패했습니다. 잠시 후 다시 시도해 주세요.'
  } finally {
    progressBusy.value = false
  }
}

// ── 산책 기록 (시터: 시작/종료, 보호자·시터: 조회) ──
// 모바일 웹이라 백그라운드 위치추적(안드로이드 포그라운드 서비스)은 불가 — 화면이 열린 동안
// 브라우저 Geolocation(watchPosition)으로만 좌표를 모은다 (충돌 V, POL-13).
const walk = ref<WalkResult | null>(null)
const walking = ref(false) // 진행 중(시작~종료)
const walkBusy = ref(false)
const walkError = ref<string | null>(null)
const collectedPoints = ref<WalkPathPoint[]>([])
let geoWatchId: number | null = null

const loadWalk = async (): Promise<void> => {
  try {
    walk.value = await getWalkApi(bookingId.value)
  } catch {
    // 조회 실패는 조용히 무시 (권한 없는 사용자 등 — 화면 진입 가드가 이미 있음)
    walk.value = null
  }
}

const stopGeoWatch = (): void => {
  if (geoWatchId !== null && navigator.geolocation) {
    navigator.geolocation.clearWatch(geoWatchId)
    geoWatchId = null
  }
}

const startWalk = async (): Promise<void> => {
  if (walkBusy.value) return
  walkError.value = null
  walkBusy.value = true
  try {
    await walkStartApi(bookingId.value)
    walking.value = true
    collectedPoints.value = []
    // 위치 수집 시작 (권한 거부/미지원이어도 시작은 유지 — 종료 시 안내)
    if (navigator.geolocation) {
      geoWatchId = navigator.geolocation.watchPosition(
        (pos) =>
          collectedPoints.value.push({
            latitude: pos.coords.latitude,
            longitude: pos.coords.longitude,
            timestamp: new Date(pos.timestamp).toISOString(),
          }),
        () => {}, // 오류는 무시 — 종료 시 좌표 없음 안내
        { enableHighAccuracy: true, maximumAge: 0 },
      )
    }
  } catch (e) {
    walkError.value =
      e instanceof ApiError ? e.message : '산책 시작에 실패했습니다. 잠시 후 다시 시도해 주세요.'
  } finally {
    walkBusy.value = false
  }
}

const endWalk = async (): Promise<void> => {
  if (walkBusy.value) return
  // 아직 좌표가 없으면(첫 GPS 픽스 지연 등) 위치 수집을 계속 살려둔다 — 여기서 watch 를 끄면
  // 좌표가 영영 쌓이지 않아 산책을 끝낼 수도 없는 상태로 갇힌다(어드버서리얼 리뷰 확정).
  if (collectedPoints.value.length === 0) {
    walkError.value = '기록된 위치가 없어요. 잠시 후 다시 시도하거나 위치 권한을 확인해 주세요.'
    return
  }
  stopGeoWatch()
  walkError.value = null
  walkBusy.value = true
  try {
    await walkEndApi(bookingId.value, collectedPoints.value)
    walking.value = false
    collectedPoints.value = []
    await loadWalk()
  } catch (e) {
    walkError.value =
      e instanceof ApiError ? e.message : '산책 종료에 실패했습니다. 잠시 후 다시 시도해 주세요.'
  } finally {
    walkBusy.value = false
  }
}

// 경로를 뷰박스 0..100 로 정규화한 SVG polyline points (외부 지도 없이 경로 형태만 표시)
const walkPolyline = computed<string>(() => {
  const pts = walk.value?.pathPoints ?? []
  if (pts.length < 2) return ''
  const lats = pts.map((p) => p.latitude)
  const lons = pts.map((p) => p.longitude)
  const minLat = Math.min(...lats)
  const maxLat = Math.max(...lats)
  const minLon = Math.min(...lons)
  const maxLon = Math.max(...lons)
  const spanLat = maxLat - minLat || 1
  const spanLon = maxLon - minLon || 1
  return pts
    .map((p) => {
      const x = ((p.longitude - minLon) / spanLon) * 100
      const y = 100 - ((p.latitude - minLat) / spanLat) * 100 // 위도↑ = 화면↑
      return `${x.toFixed(1)},${y.toFixed(1)}`
    })
    .join(' ')
})

onMounted(loadWalk)
onBeforeUnmount(stopGeoWatch)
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
          icon="mdi-timeline-text"
          title="돌봄 상세"
          subtitle="타임라인과 돌봄 기록을 확인해요"
        >
          <template #action>
            <VChip
              v-if="currentStatus"
              :color="statusColor(currentStatus)"
              variant="flat"
            >
              {{ currentStatus }}
            </VChip>
          </template>
        </PageHeader>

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

        <!-- 시터: 돌봄 진행 (체크인/체크아웃 · 산책) -->
        <VCard
          v-if="canWriteLog"
          variant="outlined"
          class="mb-4"
        >
          <VCardTitle class="text-subtitle-1">
            돌봄 진행
          </VCardTitle>
          <VCardText>
            <VAlert
              v-if="progressError"
              type="error"
              variant="tonal"
              density="compact"
              class="mb-3"
              closable
              @click:close="progressError = null"
            >
              {{ progressError }}
            </VAlert>
            <div class="d-flex flex-wrap ga-2">
              <VBtn
                color="primary"
                variant="tonal"
                prepend-icon="mdi-login-variant"
                :loading="progressBusy"
                @click="doCheck('checkin')"
              >
                체크인
              </VBtn>
              <VBtn
                color="primary"
                variant="tonal"
                prepend-icon="mdi-logout-variant"
                :loading="progressBusy"
                @click="doCheck('checkout')"
              >
                체크아웃
              </VBtn>
            </div>

            <VDivider class="my-3" />

            <VAlert
              v-if="walkError"
              type="warning"
              variant="tonal"
              density="compact"
              class="mb-3"
              closable
              @click:close="walkError = null"
            >
              {{ walkError }}
            </VAlert>
            <div class="d-flex align-center flex-wrap ga-2">
              <VBtn
                v-if="!walking"
                color="success"
                prepend-icon="mdi-walk"
                :loading="walkBusy"
                @click="startWalk"
              >
                산책 시작
              </VBtn>
              <template v-else>
                <VBtn
                  color="error"
                  prepend-icon="mdi-stop-circle-outline"
                  :loading="walkBusy"
                  @click="endWalk"
                >
                  산책 종료
                </VBtn>
                <VChip
                  color="success"
                  variant="tonal"
                  prepend-icon="mdi-map-marker-path"
                >
                  기록 중 · {{ collectedPoints.length }}개 좌표
                </VChip>
              </template>
            </div>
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

        <!-- 산책 경로 (보호자·시터) -->
        <div class="text-subtitle-1 mt-6 mb-2">
          산책 경로
        </div>
        <VCard
          v-if="!walk || !walk.walkId"
          variant="tonal"
          class="pa-6 text-center text-medium-emphasis"
        >
          아직 산책 기록이 없어요.
        </VCard>
        <VCard
          v-else
          variant="outlined"
        >
          <VCardText>
            <div class="text-body-2 text-medium-emphasis mb-2">
              {{ walk.startTime }} ~ {{ walk.endTime }} · 좌표 {{ walk.pathPoints.length }}개
            </div>
            <!-- 외부 지도 타일 없이 경로 형태만 표시 (충돌 V) -->
            <svg
              v-if="walkPolyline"
              viewBox="-5 -5 110 110"
              class="walk-path"
              preserveAspectRatio="xMidYMid meet"
            >
              <polyline
                :points="walkPolyline"
                fill="none"
                stroke="currentColor"
                stroke-width="2"
                stroke-linejoin="round"
                stroke-linecap="round"
              />
            </svg>
            <div
              v-else
              class="text-caption text-medium-emphasis"
            >
              경로를 그리려면 좌표가 2개 이상 필요해요.
            </div>
          </VCardText>
        </VCard>
      </VCol>
    </VRow>
  </VContainer>
</template>

<style scoped>
.walk-path {
  display: block;
  width: 100%;
  max-width: 320px;
  height: 200px;
  color: rgb(var(--v-theme-primary));
}
</style>
