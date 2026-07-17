<script setup lang="ts">
// SFC 블록 순서: <script setup> → <template> → <style>
// (skills/frontEnd/script-setup-vue-sfc-structure.md 규칙 1)
import { storeToRefs } from 'pinia'

import { useNotificationStore } from '@/stores/notificationStore'

const notification = useNotificationStore()
// storeToRefs 로 반응성을 유지한 채 구독 (pinia-state-management 규칙 5)
const { message, visible } = storeToRefs(notification)
</script>

<template>
  <v-app>
    <v-main>
      <router-view />
    </v-main>

    <!--
      전역 오류 알림 — 네트워크 단절·5xx 처럼 사용자가 손쓸 수 없는 오류만 여기로 온다
      (skills/frontEnd/http-client-api-standard.md 규칙 5)
    -->
    <v-snackbar
      v-model="visible"
      color="error"
      :timeout="5000"
      location="top"
    >
      {{ message }}
      <template #actions>
        <v-btn
          variant="text"
          @click="notification.dismiss()"
        >
          닫기
        </v-btn>
      </template>
    </v-snackbar>
  </v-app>
</template>

<style scoped></style>
