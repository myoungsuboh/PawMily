/**
 * 대시보드 타입 — 1_spack.md 의 dashboard/owner · dashboard/sitter 응답 정의를 따른다.
 */

/** GET /api/v1/users/{userId}/dashboard/owner (story_08_1) */
export interface OwnerDashboard {
  sitterSearch: {
    region?: string | null
    date?: string | null
    petType?: string | null
  }
  /** 스펙상 선택 필드 — 진행 중인 돌봄이 없으면 응답에서 생략된다 */
  ongoingCare?: {
    bookingId: string
    sitterName: string
    dailyLogArrived: boolean
  } | null
  recommendedSitters: {
    sitterId: string
    name: string
    rating: number | null
  }[]
}

/** GET /api/v1/users/{userId}/dashboard/sitter (story_08_2) */
export interface SitterDashboard {
  newBookings: {
    bookingId: string
    ownerName: string
    petName: string
  }[]
  upcomingSchedules: {
    scheduleId: string
    date: string
    type: string
  }[]
  /**
   * 미확인 메시지.
   * 설계에 Message 엔티티가 없어 알림(Notification)의 미읽음 행을 매핑한다.
   * sender 는 대응 필드가 없어 비어 있다 (_workspace/spec-conflicts.md 충돌 I).
   */
  unreadMessages: {
    messageId: string
    sender?: string | null
    content: string
  }[]
}
