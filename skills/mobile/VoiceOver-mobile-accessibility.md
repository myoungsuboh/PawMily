---
name: "모바일 접근성(Accessibility, a11y) 표준"
description: "iOS VoiceOver·Android TalkBack 사용자가 동등하게 앱을 쓰도록 라벨·역할·포커스·터치 타겟·동적 폰트를 양 플랫폼에서 일관 처리하는 가이드. 화면/컴포넌트를 만들거나 출시 전 접근성을 검수할 때 읽는다. 키워드: VoiceOver, TalkBack, accessibilityLabel, accessibilityHint, contentDescription, semantics, Dynamic Type, 색 대비, 터치 타겟."
---

# 모바일 접근성(Accessibility, a11y) 표준

**ID:** `SKL-MOBILE-ACCESSIBILITY`  
**범위(Scope):** AI Recommended  
**우선순위:** High  
**적용 조건:** iOS VoiceOver·Android TalkBack 사용자가 동등하게 앱을 쓰도록 라벨·역할·포커스·터치 타겟·동적 폰트를 양 플랫폼에서 일관 처리하는 가이드. 화면/컴포넌트를 만들거나 출시 전 접근성을 검수할 때 읽는다. 키워드: VoiceOver, TalkBack, accessibilityLabel, accessibilityHint, contentDescription, semantics, Dynamic Type, 색 대비, 터치 타겟.

---

## 지시사항 (Instructions)

1. iOS VoiceOver·Android TalkBack 양쪽에서 동등하게 동작하도록 라벨을 단다.
2. 관련 요소는 그룹화하고 장식 요소는 접근성 트리에서 숨긴다.
3. 터치 타겟은 최소 44pt(iOS)·48dp(Android) 이상을 확보한다.
4. 동적 폰트 크기 설정을 따르도록 고정 px 대신 스케일 단위를 쓴다.
5. 재고 변동 같은 동적 변화는 라이브 영역으로 안내한다.

## 태그

`VoiceOver` `TalkBack` `accessibilityLabel` `accessibilityHint` `contentDescription` `semantics` `Dynamic Type` `색 대비` `터치 타겟` `mobile-accessibility` `mobile` `ai-recommended`
