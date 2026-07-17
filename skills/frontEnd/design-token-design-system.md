---
name: "디자인 시스템 (Design System)"
description: "디자인 토큰을 **웹에 적용**하는 범용 표준: 스타일 우선순위, 테마(라이트/다크) 전환, 공통 시각 패턴의 재사용. 새 화면/컴포넌트의 스타일을 정하거나 다크 모드·테마를 설계하거나 하드코딩된 값을 토큰으로 정리할 때 읽는다. 토큰의 실제 값·이름 정의는 `design-system-tokens` 스킬(SoT)을 따른다. 키워드: design token, theme, dark mode, CSS variable, custom property, styling priority, glassmorphism, animation, 디자인 토큰, 테마."
---

# 디자인 시스템 (Design System)

**ID:** `SKL-DESIGN-SYSTEM`  
**범위(Scope):** AI Recommended  
**우선순위:** High  
**적용 조건:** 디자인 토큰을 **웹에 적용**하는 범용 표준: 스타일 우선순위, 테마(라이트/다크) 전환, 공통 시각 패턴의 재사용. 새 화면/컴포넌트의 스타일을 정하거나 다크 모드·테마를 설계하거나 하드코딩된 값을 토큰으로 정리할 때 읽는다. 토큰의 실제 값·이름 정의는 `design-system-tokens` 스킬(SoT)을 따른다. 키워드: design token, theme, dark mode, CSS variable, custom property, styling priority, glassmorphism, animation, 디자인 토큰, 테마.

---

## 지시사항 (Instructions)

1. 토큰 정의는 design-system-tokens를 따른다: 토큰 단일 출처, 시맨틱 변수, primitive→semantic→component 계층, 네이밍은 그 스킬(SoT)의 규칙이다. 본 스킬은 정의된 토큰을 화면에서 참조하는 것만 다룬다: 컴포넌트는 시맨틱 토큰만 칠하고 원시 값·원시 팔레트를 직접 박지 않는다.
2. 테마는 토큰 재정의로 전환: 라이트/다크 등 테마 차이는 시맨틱 토큰의 값을 테마별로 바꿔서 표현한다. 컴포넌트 코드는 테마를 몰라야 하고, 분기(if dark)를 흩뿌리지 않는다.
3. 일관된 스타일 우선순위: 토큰/시스템 유틸리티 → 공통 변수 → 컴포넌트 지역 스타일 순으로 적용한다. 같은 결정을 여러 계층에서 제각각 내리지 않는다.
4. 공통 시각 패턴은 표준화: 반복되는 시각 효과(반투명 표면, 모션/애니메이션 등)는 매번 새로 만들지 말고 공통 토큰·유틸리티·믹스인으로 정의해 재사용한다.
5. 접근성은 기본값: 색 대비·모션 축소(prefers-reduced-motion) 등 접근성 제약을 토큰·패턴 단계에서 보장한다.

## 태그

`design token` `theme` `dark mode` `CSS variable` `custom property` `styling priority` `glassmorphism` `animation` `디자인 토큰` `테마` `design-tokens` `var(--` `tailwind` `tokens.json` `design-system` `frontEnd` `ai-recommended`
