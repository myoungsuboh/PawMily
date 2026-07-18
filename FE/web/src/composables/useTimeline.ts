/**
 * 돌봄 타임라인 데이터 패칭 (서버 상태).
 *
 * skills/frontEnd/server-state-server-state.md
 *  - 규칙 1: 서버 상태는 캐시 계층으로 다룸 (전역 store 복사 금지)
 *  - 규칙 2: 로딩·에러·빈 상태를 항상 가진다 (isPending/isError/data)
 *  - 규칙 3: 쿼리 키(자원+식별자)로 캐시 정규화
 */
import { useQuery } from '@tanstack/vue-query'
import { computed, type Ref } from 'vue'

import { getTimelineApi } from '@/api/bookingApi'

/** 돌봄 타임라인 (bookingId 로 캐시 정규화). */
export const useTimeline = (bookingId: Ref<string>, enabled: Ref<boolean>) => {
  return useQuery({
    queryKey: computed(() => ['carebookings', 'timeline', bookingId.value]),
    queryFn: () => getTimelineApi(bookingId.value),
    enabled: computed(() => enabled.value && !!bookingId.value),
    staleTime: 15_000,
  })
}
