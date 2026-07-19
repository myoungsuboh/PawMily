<script setup lang="ts">
// SCREEN-04 보호자 메인 (route: /owner/dashboard)
// 1_spack.md 설명: "시터 검색, 진행 중인 돌봄, 추천 시터를 표시하는 보호자용 메인 화면"
// 호출 API: API-25 GET /users/{id}/dashboard/owner
//   (문서는 API-01 POST /pets 로 적고 있으나 화면 설명과 어긋남 — spec-conflicts.md 충돌 A-2)
// 다음 화면: /sitter/search · /carebookings/{bookingId}/detail · /favorite-sitters
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'

import { ApiError } from '@/api/client'
import { getOwnerDashboardApi } from '@/api/dashboardApi'
import { useAuthStore } from '@/stores/authStore'
import type { OwnerDashboard } from '@/types/dashboard'

const router = useRouter()
const auth = useAuthStore()

// 비동기 4상태 (skills/design/skeleton-empty-error-states.md 규칙 1)
const loading = ref(true)
const loadError = ref<string | null>(null)
const dashboard = ref<OwnerDashboard | null>(null)

const load = async (): Promise<void> => {
  if (!auth.userId) return
  loading.value = true
  loadError.value = null
  try {
    dashboard.value = await getOwnerDashboardApi(auth.userId)
  } catch (e) {
    loadError.value = e instanceof ApiError ? e.message : '대시보드를 불러오지 못했습니다.'
  } finally {
    loading.value = false
  }
}

const goToSearch = (): void => {
  router.push('/sitter/search')
}

const goToMyPets = (): void => {
  router.push('/my-pets')
}

const goToSchedules = (): void => {
  router.push('/care-schedules')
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
              icon="mdi-paw"
              size="26"
            />
          </div>
          <div>
            <p class="greet__hi">
              안녕하세요 🐾
            </p>
            <h1 class="greet__title font-display">
              오늘도 우리 아이 부탁해요
            </h1>
          </div>
        </header>

        <!-- 로딩: 콘텐츠와 같은 레이아웃의 스켈레톤 (규칙 2) -->
        <template v-if="loading">
          <VSkeletonLoader
            type="article"
            class="mb-4"
          />
          <VSkeletonLoader type="list-item-avatar-two-line" />
        </template>

        <!-- 오류: 재시도 포함 (규칙 3) -->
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
          <!-- 시터 검색 (story_08_1: 앱 실행 시 상단에 시터 검색 기능) -->
          <VCard class="hero-search mb-5">
            <VCardItem>
              <template #prepend>
                <span class="hero-search__emoji">🔎</span>
              </template>
              <VCardTitle class="hero-search__title">
                시터를 찾아볼까요?
              </VCardTitle>
              <VCardSubtitle
                v-if="dashboard.sitterSearch.petType"
                class="hero-search__sub"
              >
                {{ dashboard.sitterSearch.petType }} · {{ dashboard.sitterSearch.date }}
              </VCardSubtitle>
            </VCardItem>
            <VCardActions>
              <VBtn
                color="white"
                variant="flat"
                block
                rounded="pill"
                prepend-icon="mdi-magnify"
                class="hero-search__btn"
                @click="goToSearch"
              >
                시터 검색
              </VBtn>
            </VCardActions>
          </VCard>

          <!-- 진행 중인 돌봄 (스펙상 선택 필드 — 없으면 표시하지 않는다) -->
          <template v-if="dashboard.ongoingCare">
            <h2 class="text-subtitle-1 font-weight-bold mb-2">
              진행 중인 돌봄
            </h2>
            <VCard
              class="mb-4"
              variant="outlined"
              @click="router.push(`/carebookings/${dashboard.ongoingCare.bookingId}/detail`)"
            >
              <VCardItem>
                <template #prepend>
                  <VAvatar color="secondary">
                    <VIcon icon="mdi-hand-heart" />
                  </VAvatar>
                </template>
                <VCardTitle class="text-body-1">
                  {{ dashboard.ongoingCare.sitterName }} 시터
                </VCardTitle>
                <VCardSubtitle v-if="dashboard.ongoingCare.dailyLogArrived">
                  새 돌봄일지가 도착했어요
                </VCardSubtitle>
                <template
                  v-if="dashboard.ongoingCare.dailyLogArrived"
                  #append
                >
                  <VBadge
                    color="error"
                    dot
                  />
                </template>
              </VCardItem>
            </VCard>
          </template>

          <!-- 추천 시터 -->
          <h2 class="text-subtitle-1 font-weight-bold mb-2">
            추천 시터
          </h2>

          <!-- 빈 상태: 이유 + 행동 유도 (규칙 4) -->
          <VCard
            v-if="dashboard.recommendedSitters.length === 0"
            variant="tonal"
            class="pa-6 text-center"
          >
            <VIcon
              icon="mdi-account-search"
              size="48"
              class="mb-3"
            />
            <div class="text-body-2 mb-1">
              아직 추천할 시터가 없어요
            </div>
            <div class="text-caption text-medium-emphasis">
              심사를 통과한 시터가 등록되면 여기에 표시됩니다
            </div>
          </VCard>

          <VCard
            v-for="sitter in dashboard.recommendedSitters"
            v-else
            :key="sitter.sitterId"
            class="mb-2"
            variant="outlined"
            @click="router.push(`/sitter/${sitter.sitterId}/profile`)"
          >
            <VCardItem>
              <template #prepend>
                <VAvatar color="primary">
                  <VIcon icon="mdi-account" />
                </VAvatar>
              </template>
              <VCardTitle class="text-body-1">
                {{ sitter.name }}
              </VCardTitle>
              <VCardSubtitle v-if="sitter.rating !== null">
                <VIcon
                  icon="mdi-star"
                  size="14"
                  color="amber"
                />
                {{ sitter.rating }}
              </VCardSubtitle>
              <VCardSubtitle v-else>
                후기 없음
              </VCardSubtitle>
            </VCardItem>
          </VCard>

          <VBtn
            variant="text"
            block
            class="mt-4"
            prepend-icon="mdi-paw"
            @click="goToMyPets"
          >
            마이 펫 관리
          </VBtn>
          <VBtn
            variant="text"
            block
            class="mt-1"
            prepend-icon="mdi-calendar-heart"
            @click="goToSchedules"
          >
            돌봄 일정
          </VBtn>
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
  background: linear-gradient(145deg, var(--coral-400), var(--coral-600));
  box-shadow: var(--shadow-primary);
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

/* 히어로 검색 카드 — 코랄 그라데이션 */
.hero-search {
  background: linear-gradient(135deg, var(--coral-400) 0%, var(--coral-600) 100%);
  box-shadow: var(--shadow-primary);
}
.hero-search__emoji {
  font-size: 1.9rem;
}
.hero-search__title {
  color: #fff;
  font-family: var(--font-display);
  font-size: 1.15rem;
}
.hero-search__sub {
  color: rgba(255, 255, 255, 0.92);
}
.hero-search__btn {
  color: var(--coral-600);
  font-weight: 700;
}
</style>
