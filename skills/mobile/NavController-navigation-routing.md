---
name: "모바일 네비게이션/라우팅 설계"
description: "iOS NavigationStack과 Android Navigation Compose를 같은 멘탈 모델로 설계하기 위한 가이드. 화면 ID·딥링크·뒤로가기·결과 전달·탭/모달 구조를 통일할 때 읽는다. 키워드: NavController, NavHostController, navigate, NavGraph, NavHostFragment, deepLink, NavigationStack."
---

# 모바일 네비게이션/라우팅 설계

**ID:** `SKL-NAVIGATION-ROUTING`  
**범위(Scope):** AI Recommended  
**우선순위:** High  
**적용 조건:** iOS NavigationStack과 Android Navigation Compose를 같은 멘탈 모델로 설계하기 위한 가이드. 화면 ID·딥링크·뒤로가기·결과 전달·탭/모달 구조를 통일할 때 읽는다. 키워드: NavController, NavHostController, navigate, NavGraph, NavHostFragment, deepLink, NavigationStack.

---

## 지시사항 (Instructions)

1. 화면 식별은 문자열 대신 타입(sealed class / enum)으로 정의한다.
2. 뒤로 가기 동작을 화면마다 명시적으로 설계한다.
3. 화면 간 결과 전달은 iOS 클로저, Android SavedStateHandle로 처리한다.
4. 딥링크는 Universal Link · App Link로 등록하고 URL 포맷을 플랫폼 간 동일하게 유지한다.
5. iOS NavigationStack과 Android Navigation Compose를 같은 멘탈 모델로 설계한다.

## 태그

`NavController` `NavHostController` `navigate` `NavGraph` `NavHostFragment` `deepLink` `NavigationStack` `navigation-routing` `mobile` `ai-recommended`
