import { VueQueryPlugin } from '@tanstack/vue-query'
import { createPinia } from 'pinia'
import { createApp } from 'vue'

import { setGlobalErrorHandler, setSessionExpiredHandler } from '@/api/client'
import App from '@/App.vue'
import vuetify from '@/plugins/vuetify'
import router from '@/router'
import { useAuthStore } from '@/stores/authStore'
import { useNotificationStore } from '@/stores/notificationStore'

const app = createApp(App)

// 상태 관리 (skills/frontEnd/pinia-state-management.md) — 클라이언트 상태
const pinia = createPinia()
app.use(pinia)
app.use(router)
app.use(vuetify)
// 서버 상태 캐시 계층 (skills/frontEnd/server-state-server-state.md)
app.use(VueQueryPlugin)

// HTTP 클라이언트의 전역 에러 훅 연결
// (skills/frontEnd/http-client-api-standard.md 규칙 5:
//  네트워크·5xx 는 전역으로 알리고, 4xx 는 호출 화면이 인라인 처리)
setGlobalErrorHandler((message) => {
  useNotificationStore().showError(message)
})

// 규칙 3: 토큰 갱신까지 실패했을 때만 로그아웃시킨다
setSessionExpiredHandler(() => {
  useAuthStore().clear()
  void router.push('/auth/login')
})

app.mount('#app')
