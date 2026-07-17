/// <reference types="vite/client" />

declare module '*.vue' {
  import type { DefineComponent } from 'vue'
  const component: DefineComponent<Record<string, unknown>, Record<string, unknown>, unknown>
  export default component
}

/** vite.config.ts 의 define 으로 주입되는 백엔드 base URL */
declare const __API_BASE_URL__: string
