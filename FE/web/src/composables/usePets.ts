/**
 * 보호자 펫 목록 데이터 패칭 (서버 상태) — 돌봄 신청·일정 화면의 펫 선택기에 재사용.
 *
 * skills/frontEnd/server-state-server-state.md 규칙 1~3.
 */
import { useQuery } from '@tanstack/vue-query'
import { computed, type Ref } from 'vue'

import { listPetsApi } from '@/api/petApi'

/** 보호자(ownerId)의 펫 목록. ownerId 가 있을 때만 조회. */
export const useOwnerPets = (ownerId: Ref<string | null>) => {
  return useQuery({
    queryKey: computed(() => ['pets', 'list', ownerId.value]),
    queryFn: () => listPetsApi(ownerId.value as string),
    enabled: computed(() => !!ownerId.value),
    staleTime: 30_000,
  })
}
