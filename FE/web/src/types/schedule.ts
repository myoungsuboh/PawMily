/**
 * 돌봄 일정 관련 타입 — 1_spack.md POST /careschedules 정의를 따른다.
 */

/** 일정 종류 (ENT-03) */
export type ScheduleType =
  | 'VACCINATION'
  | 'WALK'
  | 'FEEDING'
  | 'GROOMING'
  | 'MEDICATION'
  | 'ETC'

/** POST /api/v1/careschedules 요청 본문 */
export interface CareScheduleCreateInput {
  petId: string
  userId: string
  type: ScheduleType
  /** YYYY-MM-DD, 미래 날짜 (POL-06) */
  date: string
  /** HH:MM */
  time?: string | null
  notificationEnabled?: boolean
  isRecurring?: boolean
  /** 반복 일정 시 필수 — YYYY-MM-DD */
  repeatEndDate?: string | null
}

/** POST(201) 응답 {scheduleId, type, date} */
export interface CareScheduleResult {
  scheduleId: string
  type: ScheduleType
  date: string
}
