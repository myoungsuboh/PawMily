<script setup lang="ts">
// SCREEN-11 시터 프로필 상세 (route: /sitter/{sitterId}/profile)
// 1_spack.md 설명: "시터의 상세 정보, 후기, 돌봄 신청 버튼을 표시하는 화면"
// 호출 API: API-05 GET /sitters/{sitterId} (익명 허용)
// 다음 화면: /carebookings/apply
import { computed, toRef } from 'vue'
import { useRoute, useRouter } from 'vue-router'

import { useSitterProfile } from '@/composables/useSitters'

const route = useRoute()
const router = useRouter()

const sitterId = toRef(() => route.params.sitterId as string)
const { data, isPending, isError, refetch } = useSitterProfile(sitterId)

// 평균 평점 (파생 상태는 계산 — pinia 규칙 3 정신)
const averageRating = computed(() => {
  const reviews = data.value?.reviews ?? []
  if (reviews.length === 0) return null
  const sum = reviews.reduce((acc, r) => acc + r.rating, 0)
  return Math.round((sum / reviews.length) * 10) / 10
})

const applyBooking = (): void => {
  // 돌봄 신청 화면 (SCREEN-13). 신청 대상 시터를 쿼리로 전달한다.
  router.push({
    name: 'carebooking-apply',
    query: { sitterId: sitterId.value, sitterName: data.value?.name },
  })
}

const applyRecurring = (): void => {
  // 정기 돌봄 설정 화면 (SCREEN-16).
  router.push({
    name: 'recurring-settings',
    query: { sitterId: sitterId.value, sitterName: data.value?.name },
  })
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
        <VBtn
          variant="text"
          size="small"
          prepend-icon="mdi-arrow-left"
          class="mb-2"
          @click="router.back()"
        >
          뒤로
        </VBtn>

        <!-- 로딩 스켈레톤 (규칙 2) -->
        <template v-if="isPending">
          <VSkeletonLoader type="card-avatar, article" />
        </template>

        <!-- 오류 + 재시도 (규칙 3) -->
        <VAlert
          v-else-if="isError"
          type="error"
          variant="tonal"
        >
          시터 정보를 불러오지 못했어요.
          <template #append>
            <VBtn
              variant="text"
              size="small"
              @click="refetch()"
            >
              다시 시도
            </VBtn>
          </template>
        </VAlert>

        <template v-else-if="data">
          <!-- 프로필 헤더 -->
          <VCard
            variant="outlined"
            class="mb-4"
          >
            <VCardItem>
              <template #prepend>
                <VAvatar
                  size="64"
                  color="primary"
                >
                  <VImg
                    v-if="data.profileImageUrl"
                    :src="data.profileImageUrl"
                  />
                  <VIcon
                    v-else
                    icon="mdi-account"
                    size="36"
                  />
                </VAvatar>
              </template>
              <VCardTitle class="font-display">
                {{ data.name }}
              </VCardTitle>
              <VCardSubtitle>
                <span v-if="averageRating !== null">
                  <VIcon
                    icon="mdi-star"
                    size="14"
                    color="amber"
                  />
                  {{ averageRating }} · 후기 {{ data.reviews.length }}개
                </span>
                <span v-else>아직 후기가 없어요</span>
              </VCardSubtitle>
            </VCardItem>

            <VCardText>
              <div
                v-if="data.experience"
                class="mb-2"
              >
                <span class="text-medium-emphasis text-caption">경력</span>
                <div class="text-body-2">
                  {{ data.experience }}
                </div>
              </div>
              <div
                v-if="data.careStyle"
                class="mb-3"
              >
                <span class="text-medium-emphasis text-caption">돌봄 스타일</span>
                <div class="text-body-2">
                  {{ data.careStyle }}
                </div>
              </div>

              <div
                v-if="data.careTypesOffered && data.careTypesOffered.length"
                class="mb-3"
              >
                <VChip
                  v-for="badge in data.careTypesOffered"
                  :key="badge"
                  size="small"
                  class="mr-1 mb-1"
                  color="secondary"
                  variant="tonal"
                >
                  {{ badge }}
                </VChip>
              </div>

              <div class="mb-2">
                <span class="text-medium-emphasis text-caption">돌봄 가능 동물</span>
                <div class="text-body-2">
                  {{ data.availablePetTypes.join(', ') || '-' }}
                </div>
              </div>
              <div>
                <span class="text-medium-emphasis text-caption">돌봄 가능 날짜</span>
                <div class="text-body-2">
                  {{ data.availableDates.join(', ') || '-' }}
                </div>
              </div>
            </VCardText>
          </VCard>

          <!-- 후기 -->
          <h2 class="text-subtitle-1 font-weight-bold mb-2">
            후기 {{ data.reviews.length }}개
          </h2>
          <VCard
            v-if="data.reviews.length === 0"
            variant="tonal"
            class="pa-6 text-center mb-4"
          >
            <VIcon
              icon="mdi-comment-outline"
              size="40"
              class="mb-2"
            />
            <div class="text-body-2">
              아직 작성된 후기가 없어요
            </div>
          </VCard>
          <VCard
            v-for="review in data.reviews"
            v-else
            :key="review.reviewId"
            variant="outlined"
            class="mb-2"
          >
            <VCardText>
              <div class="mb-1">
                <VIcon
                  v-for="n in review.rating"
                  :key="n"
                  icon="mdi-star"
                  size="16"
                  color="amber"
                />
              </div>
              <div class="text-body-2">
                {{ review.comment }}
              </div>
            </VCardText>
          </VCard>

          <!-- 돌봄 신청 버튼 -->
          <VBtn
            color="primary"
            size="large"
            block
            class="mt-4"
            prepend-icon="mdi-hand-heart"
            @click="applyBooking"
          >
            돌봄 신청하기
          </VBtn>
          <VBtn
            color="primary"
            variant="outlined"
            block
            class="mt-2"
            prepend-icon="mdi-calendar-sync"
            @click="applyRecurring"
          >
            정기 돌봄 신청
          </VBtn>
        </template>
      </VCol>
    </VRow>
  </VContainer>
</template>

<style scoped></style>
