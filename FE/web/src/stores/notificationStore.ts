/**
 * 전역 알림(토스트) 상태.
 *
 * skills/frontEnd/http-client-api-standard.md 규칙 5:
 * "'사용자가 손쓸 수 없는 오류'(네트워크 끊김·서버 5xx)는 전역으로(예: 토스트) 알리고,
 *  '사용자 입력/맥락에 달린 오류'(4xx)는 호출한 화면이 인라인으로 처리한다"
 *
 * skills/frontEnd/pinia-state-management.md 규칙 7: 도메인 단위 모듈화.
 */
import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useNotificationStore = defineStore('notification', () => {
  const message = ref<string | null>(null)
  const visible = ref(false)

  const showError = (text: string): void => {
    message.value = text
    visible.value = true
  }

  const dismiss = (): void => {
    visible.value = false
  }

  return { message, visible, showError, dismiss }
})
