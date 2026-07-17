import { fileURLToPath, URL } from 'node:url'

import vue from '@vitejs/plugin-vue'
import { defineConfig, loadEnv } from 'vite'
import vuetify from 'vite-plugin-vuetify'

// SVC-02 모바일 웹 프론트엔드
// 설계 근거: 3_architecture.md §2 — Tech Stack: Vue.js
export default defineConfig(({ mode }) => {
  // .env 는 저장소 루트에 있으므로 상위 디렉토리에서 로드
  const env = loadEnv(mode, fileURLToPath(new URL('../../', import.meta.url)), '')

  return {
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
    define: {
      // 백엔드 base URL 은 런타임 주입 (skills/security/env-secrets-management.md 규칙 1)
      __API_BASE_URL__: JSON.stringify(env.VITE_API_BASE_URL ?? 'http://localhost:8080'),
    },
    build: {
      outDir: 'dist',
      sourcemap: mode !== 'production',
    },
  }
})
