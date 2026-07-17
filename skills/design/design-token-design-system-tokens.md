---
name: "디자인 시스템 & 토큰 (Design System & Tokens)"
description: "디자인 토큰(색상·타이포·간격·반경)의 값과 네이밍을 정의하는 단일 권위(SoT)이자 재사용 컴포넌트 라이브러리 구축 가이드. 새 화면·컴포넌트를 만들거나 스타일·토큰 이름을 정할 때 읽는다. 웹 적용·테마 전환은 FE `design-system` 스킬을 함께 본다. 키워드: design-token, css-variable, --color, theme, storybook, variant, token."
---

# 디자인 시스템 & 토큰 (Design System & Tokens)

**ID:** `SKL-DESIGN-SYSTEM-TOKENS`  
**범위(Scope):** AI Recommended  
**우선순위:** High  
**적용 조건:** 디자인 토큰(색상·타이포·간격·반경)의 값과 네이밍을 정의하는 단일 권위(SoT)이자 재사용 컴포넌트 라이브러리 구축 가이드. 새 화면·컴포넌트를 만들거나 스타일·토큰 이름을 정할 때 읽는다. 웹 적용·테마 전환은 FE `design-system` 스킬을 함께 본다. 키워드: design-token, css-variable, --color, theme, storybook, variant, token.

---

## 지시사항 (Instructions)

1. 모든 색상·간격·폰트·반경은 디자인 토큰 변수(CSS Custom Properties 또는 테마 객체)로만 쓰고 하드코딩하지 않는다.
2. 컴포넌트는 props로 variant·size·state를 받아 내부에서 토큰을 조합한다: 외부에서 직접 스타일 오버라이드 금지.
3. 신규 컴포넌트 작성 전 기존 컴포넌트 재사용 가능성을 먼저 확인한다.
4. 컴포넌트 문서(Storybook 또는 README)에 usage example 을 필수로 포함한다.
5. 토큰 이름은 계층(category-role-modifier, 예: color-text-primary) 구조를 따른다.

## 태그

`design-token` `css-variable` `--color` `theme` `storybook` `variant` `token` `design-system-tokens` `design` `ai-recommended`
