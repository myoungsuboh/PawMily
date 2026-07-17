import { createPinia } from 'pinia'
import { createApp } from 'vue'

import App from '@/App.vue'
import vuetify from '@/plugins/vuetify'
import router from '@/router'

const app = createApp(App)

// 상태 관리 (skills/frontEnd/pinia-state-management.md)
app.use(createPinia())
app.use(router)
app.use(vuetify)

app.mount('#app')
