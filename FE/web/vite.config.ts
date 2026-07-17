import { fileURLToPath, URL } from 'node:url'

import vue from '@vitejs/plugin-vue'
import { defineConfig } from 'vite'
import vuetify from 'vite-plugin-vuetify'

// SVC-02 모바일 웹 프론트엔드
// 설계 근거: 3_architecture.md §2 — Tech Stack: Vue.js
//
// 백엔드 주소는 Vite 표준 방식(import.meta.env.VITE_*)으로 읽는다.
// 값은 FE/web/.env* 에 둔다 — src/api/endpoints.ts 참조.
export default defineConfig(({ mode }) => ({
  plugins: [
    vue(),
    // Vuetify 컴포넌트 자동 임포트 (skills/frontEnd/vuetify-ui-vuetify.md)
    vuetify({ autoImport: true }),
  ],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url)),
    },
  },
  server: {
    port: 5173,
    // 모바일 실기기 테스트를 위해 LAN 바인딩 허용
    host: true,
  },
  build: {
    outDir: 'dist',
    sourcemap: mode !== 'production',
  },
}))
