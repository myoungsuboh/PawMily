<script setup lang="ts">
// 화면 상단 공용 헤더 — 파스텔 아이콘 배지 + 라운드 폰트 제목(+부제) + 우측 액션 슬롯.
// skills/design/design-token-design-system-tokens.md 규칙 3: 반복 패턴은 공통 컴포넌트로 재사용.
// tokens.css 의 의미 토큰만 참조하고 색을 하드코딩하지 않는다.
withDefaults(
  defineProps<{
    icon: string
    title: string
    subtitle?: string
    tone?: 'coral' | 'mint' | 'butter' | 'blush'
  }>(),
  { subtitle: '', tone: 'coral' },
)
</script>

<template>
  <header class="page-head">
    <span :class="['page-head__badge', `is-${tone}`]">
      <VIcon
        :icon="icon"
        size="24"
      />
    </span>
    <div class="page-head__text">
      <h1 class="page-head__title font-display">
        {{ title }}
      </h1>
      <p
        v-if="subtitle"
        class="page-head__sub"
      >
        {{ subtitle }}
      </p>
    </div>
    <div
      v-if="$slots.action"
      class="page-head__action"
    >
      <slot name="action" />
    </div>
  </header>
</template>

<style scoped>
.page-head {
  display: flex;
  align-items: center;
  gap: 13px;
  margin-bottom: 20px;
}
.page-head__badge {
  display: grid;
  place-items: center;
  width: 48px;
  height: 48px;
  flex-shrink: 0;
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-xs);
}
.page-head__badge.is-coral {
  background: var(--coral-100);
  color: var(--coral-600);
}
.page-head__badge.is-mint {
  background: var(--mint-100);
  color: var(--mint-600);
}
.page-head__badge.is-butter {
  background: var(--butter-100);
  color: #a56b00;
}
.page-head__badge.is-blush {
  background: var(--blush-100);
  color: var(--blush-500);
}
.page-head__text {
  flex: 1;
  min-width: 0;
}
.page-head__title {
  font-size: 1.4rem;
  color: var(--color-heading);
  margin: 0;
  line-height: 1.2;
}
.page-head__sub {
  font-size: 0.85rem;
  color: var(--color-muted);
  margin: 2px 0 0;
  font-weight: 500;
}
.page-head__action {
  flex-shrink: 0;
}
</style>
