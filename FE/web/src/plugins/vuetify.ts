/**
 * Vuetify 플러그인 설정
 *
 * 설계 근거: 00-ORCHESTRATOR Phase 3 Task 3.4 — Target Skill: frontEnd/vuetify-ui-vuetify.md
 * 디자인 토큰은 skills/frontEnd/design-token-design-system.md 에 따라 테마에 중앙 정의한다.
 *
 * 컨셉: "복숭아 크림 & 민트" — 따뜻하고 아기자기한 펫 돌봄 감성.
 * ⚠️ 아래 색상 값은 src/styles/tokens.css 의 primitive 팔레트와 짝을 이룬다(둘을 함께 바꾼다).
 *    Vuetify 컴포넌트(색 이름: primary 등)는 이 테마를, 순수 CSS 는 tokens.css 를 참조한다.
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
          // 표면 — 크림 배경 + 흰 카드
          background: '#FFF8F1',
          surface: '#FFFFFF',
          'surface-bright': '#FFFFFF',
          'surface-variant': '#FFF3EA',
          'on-surface-variant': '#57433A',

          // 브랜드
          primary: '#F26E45', // 코랄(복숭아)
          secondary: '#1FA38C', // 민트
          accent: '#FFC24B', // 버터옐로

          // 상태
          error: '#E24141',
          info: '#2E8BD0',
          success: '#3CAE7A',
          warning: '#F2A63B',

          // 대비(가독성)
          'on-primary': '#FFFFFF',
          'on-secondary': '#FFFFFF',
          'on-accent': '#3A2A20',
          'on-background': '#57433A',
          'on-surface': '#57433A',

          // 커스텀 색 — 하트·배지·강조 등
          blush: '#F26A8D',
          butter: '#FFC24B',
          cream: '#FFF3EA',
          ink: '#3A2A20',
        },
        variables: {
          'border-color': '#57433A',
          'border-opacity': 0.1,
          'high-emphasis-opacity': 0.92,
          'medium-emphasis-opacity': 0.66,
          'theme-on-surface': '#57433A',
        },
      },
    },
  },
  // 전역 컴포넌트 기본값 — 동글동글하게(아기자기)
  defaults: {
    VCard: { rounded: 'xl' },
    VBtn: { variant: 'flat', rounded: 'pill' },
    VChip: { rounded: 'pill' },
    VTextField: { variant: 'outlined', density: 'comfortable', rounded: 'lg' },
    VTextarea: { variant: 'outlined', rounded: 'lg' },
    VSelect: { variant: 'outlined', density: 'comfortable', rounded: 'lg' },
    VCombobox: { variant: 'outlined', density: 'comfortable', rounded: 'lg' },
    VAlert: { rounded: 'lg' },
    VDialog: { rounded: 'xl' },
    VList: { rounded: 'lg' },
  },
})
