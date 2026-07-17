/// <reference types="vite/client" />

declare module '*.vue' {
  import type { DefineComponent } from 'vue'
  const component: DefineComponent<Record<string, unknown>, Record<string, unknown>, unknown>
  export default component
}

/**
 * FE/web/.env* 로 주입되는 환경변수.
 * VITE_ 접두사가 붙은 값만 클라이언트 번들에 노출된다 — 시크릿 금지.
 */
interface ImportMetaEnv {
  readonly VITE_USER_AUTH_API?: string
  readonly VITE_PET_API?: string
  readonly VITE_SITTER_API?: string
  readonly VITE_CARE_BOOKING_API?: string
  readonly VITE_CARE_SCHEDULE_API?: string
  readonly VITE_CARE_PROGRESS_API?: string
  readonly VITE_PAYMENT_API?: string
  readonly VITE_DISPUTE_API?: string
  /** 개발용 소셜 로그인 스텁 (_workspace/decisions.md DEC-06) */
  readonly VITE_SOCIAL_STUB?: string
}

interface ImportMeta {
  readonly env: ImportMetaEnv
}