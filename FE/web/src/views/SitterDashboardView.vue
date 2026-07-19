<script setup lang="ts">
// SCREEN-10 시터 메인 (route: /sitter/dashboard)
// 1_spack.md 설명: "새로운 돌봄 신청, 예정된 돌봄 일정, 미확인 메시지를 표시하는 시터용 메인 화면"
// 호출 API: API-26 GET /users/{id}/dashboard/sitter
//   (문서는 API-02 PATCH /pets/{petId} 로 적고 있으나 화면 설명과 어긋남 — spec-conflicts.md 충돌 A-2)
// 다음 화면: /carebookings/{bookingId}/detail
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'

import { ApiError } from '@/api/client'
import { getSitterDashboardApi } from '@/api/dashboardApi'
import { useAuthStore } from '@/stores/authStore'
import type { SitterDashboard } from '@/types/dashboard'

const router = useRouter()
const auth = useAuthStore()

// 비동기 4상태 (skills/design/skeleton-empty-error-states.md 규칙 1)
const loading = ref(true)
const loadError = ref<string | null>(null)
const dashboard = ref<SitterDashboard | null>(null)

const load = async (): Promise<void> => {
  if (!auth.userId) return
  loading.value = true
  loadError.value = null
  try {
    dashboard.value = await getSitterDashboardApi(auth.userId)
  } catch (e) {
    loadError.value = e instanceof ApiError ? e.message : '대시보드를 불러오지 못했습니다.'
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<template>
  <VContainer class="pa-4">
    <VRow>
      <VCol
        cols="12"
        md="8"
        class="mx-auto"
      >
        <header class="greet mb-5">
          <div class="greet__avatar floaty-slow">
            <VIcon
              icon="mdi-hand-heart"
              size="26"
            />
          </div>
          <div>
            <p class="greet__hi">
              시터 홈 🐾
            </p>
            <h1 class="greet__title font-display">
              오늘도 좋은 하루 보내세요
            </h1>
          </div>
        </header>

        <template v-if="loading">
          <VSkeletonLoader
            type="article"
            class="mb-4"
          />
          <VSkeletonLoader type="list-item-two-line" />
        </template>

        <VAlert
          v-else-if="loadError"
          type="error"
          variant="tonal"
        >
          {{ loadError }}
          <template #append>
            <VBtn
              variant="text"
              size="small"
              @click="load"
            >
              다시 시도
            </VBtn>
          </template>
        </VAlert>

        <template v-else-if="dashboard">
          <!-- 새로운 돌봄 신청 (story_08_2) -->
          <h2 class="text-subtitle-1 font-weight-bold mb-2">
            새로운 돌봄 신청
            <VChip
              v-if="dashboard.newBookings.length"
              color="error"
              size="x-small"
              class="ml-1"
            >
              {{ dashboard.newBookings.length }}
            </VChip>
          </h2>

          <VCard
            v-if="dashboard.newBookings.length === 0"
            variant="tonal"
            class="pa-6 text-center mb-4"
          >
            <VIcon
              icon="mdi-inbox"
              size="48"
              class="mb-3"
            />
            <div class="text-body-2 mb-1">
              새로 들어온 신청이 없어요
            </div>
            <div class="text-caption text-medium-emphasis">
              프로필을 채워두면 보호자에게 더 잘 보여요
            </div>
          </VCard>

          <VCard
            v-for="booking in dashboard.newBookings"
            v-else
            :key="booking.bookingId"
            class="mb-2"
            variant="outlined"
            @click="
              router.push({
                name: 'carebooking-detail',
                params: { bookingId: booking.bookingId },
                query: { status: 'PENDING' },
              })
            "
          >
            <VCardItem>
              <template #prepend>
                <VAvatar color="primary">
                  <VIcon icon="mdi-paw" />
                </VAvatar>
              </template>
              <VCardTitle class="text-body-1">
                {{ booking.petName }}
              </VCardTitle>
              <VCardSubtitle>{{ booking.ownerName }}</VCardSubtitle>
            </VCardItem>
          </VCard>

          <!-- 예정된 돌봄 일정 -->
          <h2 class="text-subtitle-1 font-weight-bold mb-2 mt-6">
            예정된 돌봄 일정
          </h2>
          <VCard
            v-if="dashboard.upcomingSchedules.length === 0"
            variant="tonal"
            class="pa-6 text-center mb-4"
          >
            <VIcon
              icon="mdi-calendar-blank"
              size="48"
              class="mb-3"
            />
            <div class="text-body-2">
              예정된 일정이 없어요
            </div>
          </VCard>
          <VList
            v-else
            class="mb-4"
          >
            <VListItem
              v-for="schedule in dashboard.upcomingSchedules"
              :key="schedule.scheduleId"
              :title="schedule.type"
              :subtitle="schedule.date"
              prepend-icon="mdi-calendar-check"
            />
          </VList>

          <!-- 미확인 메시지 (충돌 I: 알림의 미읽음 항목을 매핑) -->
          <h2 class="text-subtitle-1 font-weight-bold mb-2 mt-6">
            미확인 알림
          </h2>
          <VCard
            v-if="dashboard.unreadMessages.length === 0"
            variant="tonal"
            class="pa-6 text-center"
          >
            <VIcon
              icon="mdi-bell-outline"
              size="48"
              class="mb-3"
            />
            <div class="text-body-2">
              새 알림이 없어요
            </div>
          </VCard>
          <VList v-else>
            <VListItem
              v-for="message in dashboard.unreadMessages"
              :key="message.messageId"
              :title="message.sender ?? '알림'"
              :subtitle="message.content"
              prepend-icon="mdi-bell"
            />
          </VList>
        </template>
      </VCol>
    </VRow>
  </VContainer>
</template>

<style scoped>
/* 인사 헤더 */
.greet {
  display: flex;
  align-items: center;
  gap: 14px;
}
.greet__avatar {
  display: grid;
  place-items: center;
  width: 56px;
  height: 56px;
  flex-shrink: 0;
  border-radius: var(--radius-pill);
  color: #fff;
  background: linear-gradient(145deg, var(--mint-400), var(--mint-600));
  box-shadow: var(--shadow-secondary);
}
.greet__hi {
  margin: 0;
  font-size: 0.9rem;
  font-weight: 600;
  color: var(--color-muted);
}
.greet__title {
  margin: 2px 0 0;
  font-size: 1.35rem;
  color: var(--color-heading);
  line-height: 1.25;
}
</style>
