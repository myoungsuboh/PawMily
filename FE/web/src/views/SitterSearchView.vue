<script setup lang="ts">
// SCREEN-07 시터 검색 (route: /sitter/search)
// 1_spack.md 설명: "시터 검색 필터 및 검색 결과를 표시하는 화면"
// 호출 API: API-04 GET /sitters (익명 허용)
// 다음 화면: /sitter/{sitterId}/profile
//
// 서버 상태는 vue-query 로 (skills/frontEnd/server-state-server-state.md).
// 로딩/에러/빈 4상태 명시 (skills/design/skeleton-empty-error-states.md).
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router'

import PageHeader from '@/components/PageHeader.vue'
import { useSitterSearch } from '@/composables/useSitters'
import type { SitterSearchParams } from '@/types/sitter'

const router = useRouter()

const petTypeOptions = [
  { title: '강아지', value: 'DOG' },
  { title: '고양이', value: 'CAT' },
  { title: '기타', value: 'ETC' },
]
const careTypeOptions = [
  { title: '전체', value: '' },
  { title: '위탁 돌봄', value: 'BOARDING' },
  { title: '방문 돌봄', value: 'VISITING' },
]
const sortOptions = [
  { title: '후기 많은 순', value: 'REVIEW_COUNT' },
  { title: '가까운 순', value: 'DISTANCE' },
]

// 폼 입력 (클라이언트 상태)
const region = ref('')
const date = ref('')
const petType = ref<'DOG' | 'CAT' | 'ETC'>('DOG')
const careType = ref<'' | 'BOARDING' | 'VISITING'>('')
const sortBy = ref<'REVIEW_COUNT' | 'DISTANCE'>('REVIEW_COUNT')

// 검색 실행 여부 — '검색' 버튼을 눌러 확정된 조건만 쿼리로 넘긴다
const submitted = ref<SitterSearchParams | null>(null)
const searchEnabled = computed(() => submitted.value !== null)
const params = computed<SitterSearchParams>(
  () => submitted.value ?? { region: '', date: '', petType: 'DOG' },
)

const { data, isPending, isError, refetch, isFetching } = useSitterSearch(params, searchEnabled)

const canSearch = computed(() => region.value.trim().length > 0 && date.value.length > 0)

const runSearch = (): void => {
  if (!canSearch.value) return
  submitted.value = {
    region: region.value.trim(),
    date: date.value,
    petType: petType.value,
    careType: careType.value,
    sortBy: sortBy.value,
  }
}

const openProfile = (sitterId: string): void => {
  router.push(`/sitter/${sitterId}/profile`)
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
          icon="mdi-magnify"
          title="시터 검색"
          subtitle="우리 동네 믿음직한 시터를 찾아보세요"
        />

        <!-- 검색 필터 -->
        <VCard
          variant="tonal"
          class="mb-4 pa-2"
        >
          <VCardText>
            <VRow dense>
              <VCol
                cols="12"
                md="6"
              >
                <VTextField
                  v-model="region"
                  label="지역 *"
                  placeholder="예: 서울"
                  prepend-inner-icon="mdi-map-marker"
                  hide-details
                  @keyup.enter="runSearch"
                />
              </VCol>
              <VCol
                cols="12"
                md="6"
              >
                <VTextField
                  v-model="date"
                  label="돌봄 날짜 *"
                  type="date"
                  hide-details
                />
              </VCol>
              <VCol
                cols="12"
                md="4"
              >
                <VSelect
                  v-model="petType"
                  :items="petTypeOptions"
                  label="동물 종류 *"
                  hide-details
                />
              </VCol>
              <VCol
                cols="12"
                md="4"
              >
                <VSelect
                  v-model="careType"
                  :items="careTypeOptions"
                  label="돌봄 유형"
                  hide-details
                />
              </VCol>
              <VCol
                cols="12"
                md="4"
              >
                <VSelect
                  v-model="sortBy"
                  :items="sortOptions"
                  label="정렬"
                  hide-details
                />
              </VCol>
            </VRow>
          </VCardText>
          <VCardActions>
            <VBtn
              color="primary"
              variant="flat"
              block
              prepend-icon="mdi-magnify"
              :disabled="!canSearch"
              :loading="isFetching"
              @click="runSearch"
            >
              검색
            </VBtn>
          </VCardActions>
        </VCard>

        <!-- 검색 전 안내 -->
        <VCard
          v-if="!searchEnabled"
          variant="outlined"
          class="pa-8 text-center"
        >
          <VIcon
            icon="mdi-magnify"
            size="48"
            color="primary"
            class="mb-3"
          />
          <div class="text-body-2 text-medium-emphasis">
            지역과 날짜를 입력하고 검색해 보세요
          </div>
        </VCard>

        <template v-else>
          <!-- 로딩 스켈레톤 (규칙 2) -->
          <template v-if="isPending">
            <VSkeletonLoader
              v-for="n in 3"
              :key="n"
              type="list-item-avatar-two-line"
              class="mb-2"
            />
          </template>

          <!-- 오류 + 재시도 (규칙 3) -->
          <VAlert
            v-else-if="isError"
            type="error"
            variant="tonal"
          >
            검색 중 문제가 발생했어요.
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

          <!-- 빈 결과 (규칙 4) -->
          <VCard
            v-else-if="!data || data.length === 0"
            variant="tonal"
            class="pa-8 text-center"
          >
            <VIcon
              icon="mdi-account-search-outline"
              size="48"
              class="mb-3"
            />
            <div class="text-body-1 mb-1">
              조건에 맞는 시터가 없어요
            </div>
            <div class="text-body-2 text-medium-emphasis">
              날짜나 지역을 바꿔서 다시 검색해 보세요
            </div>
          </VCard>

          <!-- 결과 -->
          <VCard
            v-for="sitter in data"
            v-else
            :key="sitter.sitterId"
            class="mb-2"
            variant="outlined"
            @click="openProfile(sitter.sitterId)"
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
              <VCardSubtitle>
                <VIcon
                  v-if="sitter.rating !== null"
                  icon="mdi-star"
                  size="14"
                  color="amber"
                />
                <span v-if="sitter.rating !== null">{{ sitter.rating }}</span>
                <span v-else>후기 없음</span>
              </VCardSubtitle>
              <div class="mt-1">
                <VChip
                  v-for="badge in sitter.careTypesOffered"
                  :key="badge"
                  size="x-small"
                  class="mr-1"
                  color="secondary"
                  variant="tonal"
                >
                  {{ badge }}
                </VChip>
              </div>
            </VCardItem>
          </VCard>
        </template>
      </VCol>
    </VRow>
  </VContainer>
</template>

<style scoped></style>
