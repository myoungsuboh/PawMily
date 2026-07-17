/**
 * Vuetify 플러그인 설정
 *
 * 설계 근거: 00-ORCHESTRATOR Phase 3 Task 3.4 — Target Skill: frontEnd/vuetify-ui-vuetify.md
 * 디자인 토큰은 skills/frontEnd/design-token-design-system.md 에 따라 테마에 중앙 정의한다.
 */
import '@mdi/font/css/materialdesignicons.css'
import 'vuetify/styles'

import { createVuetify } from 'vuetify'
import { aliases, mdi } from 'vuetify/iconsets/mdi'

export default createVuetify({
  icons: {
    defaultSet: 'mdi',
    aliases,
    sets: { mdi },
  },
  theme: {
    defaultTheme: 'petcareLight',
    themes: {
      petcareLight: {
        dark: false,
        colors: {
          primary: '#4CAF50',
          secondary: '#FF9800',
          error: '#E53935',
          warning: '#FB8C00',
          info: '#1E88E5',
          success: '#43A047',
        },
      },
    },
  },
  defaults: {
    VBtn: { variant: 'flat' },
    VTextField: { variant: 'outlined', density: 'comfortable' },
  },
})
