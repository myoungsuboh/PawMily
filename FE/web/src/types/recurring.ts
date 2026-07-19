/**
 * 정기 돌봄 관련 타입 — 1_spack.md POST /recurring-carebookings 정의를 따른다.
 */
import type { CareType } from '@/types/booking'

/** 정기 돌봄 상태 */
export type RecurringStatus = 'ACTIVE' | 'PAUSED' | 'CANCELLED'

/** 반복 요일 (java.time.DayOfWeek 이름과 일치) */
export type DayOfWeek =
  | 'MONDAY'
  | 'TUESDAY'
  | 'WEDNESDAY'
  | 'THURSDAY'
  | 'FRIDAY'
  | 'SATURDAY'
  | 'SUNDAY'

/** POST /recurring-carebookings 요청 본문 */
export interface RecurringCreateInput {
  ownerId: string
  sitterId: string
  petId: string
  careType: CareType
  repeatDays: DayOfWeek[]
  startTime: string
  endTime: string
  startDate: string
  endDate?: string | null
  paymentMethodId: string
}

/** POST(201) 응답 {recurringBookingId, status} */
export interface RecurringCreateResult {
  recurringBookingId: string
  status: RecurringStatus
}
