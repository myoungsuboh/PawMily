/**
 * 대시보드 API 호출 (SVC-10 펫 관리 서비스).
 *
 * 배치 근거: 1_spack.md 와 3_architecture.md 가 이 두 API 는 서로 일치하여 펫 관리 서비스로 지정
 * (_workspace/spec-conflicts.md 충돌 J).
 */
import client from '@/api/client'
import { SERVICE } from '@/api/endpoints'
import type { OwnerDashboard, SitterDashboard } from '@/types/dashboard'

const BASE = SERVICE.pet

/** GET /api/v1/users/{userId}/dashboard/owner — 보호자 메인 (SCREEN-04) */
export const getOwnerDashboardApi = async (userId: string): Promise<OwnerDashboard> => {
  const { data } = await client.get<OwnerDashboard>(`${BASE}/api/v1/users/${userId}/dashboard/owner`)
  return data
}

/** GET /api/v1/users/{userId}/dashboard/sitter — 시터 메인 (SCREEN-10) */
export const getSitterDashboardApi = async (userId: string): Promise<SitterDashboard> => {
  const { data } = await client.get<SitterDashboard>(`${BASE}/api/v1/users/${userId}/dashboard/sitter`)
  return data
}
