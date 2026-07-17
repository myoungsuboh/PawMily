---
name: "모바일 UI 디자인 시스템 구축"
description: "iOS·Android에서 색·타이포·스페이싱·컴포넌트 토큰을 같은 이름으로 정의하고 재사용 컴포넌트로 묶는 규칙. 새 화면을 만들거나 스타일·토큰을 정할 때, 디자이너 토큰을 양 플랫폼에 일관되게 옮길 때 읽는다. 키워드: DesignTokens, Material3, MaterialTheme, Compose, SwiftUI, ViewModifier, 다크모드, 디자인 시스템."
---

# 모바일 UI 디자인 시스템 구축

**ID:** `SKL-UI-DESIGN-SYSTEM`  
**범위(Scope):** AI Recommended  
**우선순위:** High  
**적용 조건:** iOS·Android에서 색·타이포·스페이싱·컴포넌트 토큰을 같은 이름으로 정의하고 재사용 컴포넌트로 묶는 규칙. 새 화면을 만들거나 스타일·토큰을 정할 때, 디자이너 토큰을 양 플랫폼에 일관되게 옮길 때 읽는다. 키워드: DesignTokens, Material3, MaterialTheme, Compose, SwiftUI, ViewModifier, 다크모드, 디자인 시스템.

---

## 지시사항 (Instructions)

1. 색·타이포·간격을 디자인 토큰으로 정의해 양 플랫폼에서 공유한다.
2. 화면 코드는 항상 의미 토큰 이상만 참조하고, raw 팔레트(blue500)를 직접 쓰지 않는다.
3. iOS·Android 공통 컴포넌트 카탈로그를 유지하고 화면마다 버튼을 새로 만들지 않는다.
4. 다크 모드 색상을 토큰으로 함께 정의한다.
5. 간격은 4의 배수 스케일로 통일하고 매직넘버를 쓰지 않는다.
6. 플랫폼 기본 UX 관례(iOS HIG·Android Material)를 존중한다.

## 태그

`DesignTokens` `Material3` `MaterialTheme` `Compose` `SwiftUI` `ViewModifier` `다크모드` `디자인 시스템` `ui-design-system` `mobile` `ai-recommended`
