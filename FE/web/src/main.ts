import { VueQueryPlugin } from '@tanstack/vue-query'
import { createPinia } from 'pinia'
import { createApp } from 'vue'

import { setGlobalErrorHandler, setSessionExpiredHandler } from '@/api/client'
import App from '@/App.vue'
import vuetify from '@/plugins/vuetify'
import router from '@/router'
import { useAuthStore } from '@/stores/authStore'
import { useNotificationStore } from '@/stores/notificationStore'

// 아기자기한 라운드 폰트(로컬 번들) — Jua(제목/브랜드) + Noto Sans KR(본문).
// 외부 CDN 대신 @fontsource 로 번들해 CSP·오프라인에 강하다. tokens.css 의 --font-* 와 짝.
import '@fontsource/jua/400.css'
import '@fontsource/noto-sans-kr/400.css'
import '@fontsource/noto-sans-kr/500.css'
import '@fontsource/noto-sans-kr/700.css'

// 디자인 토큰 → 전역 스킨 순으로 로드한다. Vuetify 스타일(위 plugins/vuetify)
// 이후에 와서 기본 머티리얼 룩을 "복숭아 크림 & 민트" 감성으로 덮어쓴다.
// (skills/frontEnd/design-token-design-system.md 규칙 3: 토큰 → 공통 → 컴포넌트 순)
import '@/styles/tokens.css'
import '@/styles/global.css'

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
