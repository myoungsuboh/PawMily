/**
 * 시터 검색·프로필 데이터 패칭 (서버 상태).
 *
 * skills/frontEnd/server-state-server-state.md
 *  - 규칙 1: 서버 상태는 클라이언트 상태와 분리 — 전역 store 에 복사하지 않고 캐시 계층으로 다룬다
 *  - 규칙 2: 로딩·에러·빈 상태를 항상 가진다 (vue-query 의 isPending/isError/data)
 *  - 규칙 3: 쿼리 키(자원+파라미터)로 캐시 정규화 → 같은 검색의 중복 요청 자동 합쳐짐
 *  - 규칙 4: stale-while-revalidate (vue-query 기본 동작)
 */
import { useQuery } from '@tanstack/vue-query'
import { computed, type Ref } from 'vue'

import { getSitterProfileApi, searchSittersApi } from '@/api/sitterApi'
import type { SitterSearchParams } from '@/types/sitter'

/**
 * 시터 검색.
 *
 * @param params    반응형 검색 조건
 * @param enabled   검색을 실행할지 (필수값이 채워졌을 때만 — 규칙 3 의 키 안정성)
 */
export const useSitterSearch = (params: Ref<SitterSearchParams>, enabled: Ref<boolean>) => {
  return useQuery({
    // 규칙 3: 자원 + 파라미터로 쿼리 키 구성 → 같은 조건은 캐시 재사용
    queryKey: ['sitters', 'search', params],
    queryFn: () => searchSittersApi(params.value),
    enabled,
    // 검색 결과는 잠깐 신선하게 유지 (POL-17 2초 이내 응답 + 반복 검색 캐시 활용)
    staleTime: 30_000,
  })
}

/** 시터 프로필 (sitterId 로 캐시 정규화). */
export const useSitterProfile = (sitterId: Ref<string>) => {
  return useQuery({
    queryKey: computed(() => ['sitters', 'profile', sitterId.value]),
    queryFn: () => getSitterProfileApi(sitterId.value),
    enabled: computed(() => !!sitterId.value),
    staleTime: 60_000,
  })
}
