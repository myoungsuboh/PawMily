---
name: "모바일 테스트/디버깅 가이드"
description: "ViewModel 단위 테스트, UI 스냅샷/인스트루먼트 테스트, 네트워크 모킹, 실기기 디버깅을 iOS/Android 양쪽으로 정리한 표준. 테스트를 새로 짜거나 CI 셋을 정할 때, 크래시·회귀를 디버깅할 때 읽는다. 바이브 코딩에서도 ViewModel 단위 테스트는 필수. 키워드: junit, XCTest, espresso, @Test, assertEquals, XCAssert, mockk, Mockito, MockWebServer, Crashlytics."
---

# 모바일 테스트/디버깅 가이드

**ID:** `SKL-TESTING-DEBUGGING`  
**범위(Scope):** AI Recommended  
**우선순위:** High  
**적용 조건:** ViewModel 단위 테스트, UI 스냅샷/인스트루먼트 테스트, 네트워크 모킹, 실기기 디버깅을 iOS/Android 양쪽으로 정리한 표준. 테스트를 새로 짜거나 CI 셋을 정할 때, 크래시·회귀를 디버깅할 때 읽는다. 바이브 코딩에서도 ViewModel 단위 테스트는 필수. 키워드: junit, XCTest, espresso, @Test, assertEquals, XCAssert, mockk, Mockito, MockWebServer, Crashlytics.

---

## 지시사항 (Instructions)

1. 비즈니스 로직은 단위 테스트로, UI는 스냅샷·컴포넌트 테스트로 검증한다.
2. 핵심 플로우만 UI 자동화 테스트로 다룬다 (양은 적게, Happy path 위주).
3. 네트워크·시간 의존은 모킹해 결정적(deterministic)으로 만든다.
4. 크래시는 디바이스 로그(Logcat·Console)로 스택을 확인한다.
5. 릴리즈 빌드는 난독화 매핑 파일(dSYM·Mapping)로 스택을 복원한다.

## 태그

`junit` `XCTest` `espresso` `@Test` `assertEquals` `XCAssert` `mockk` `Mockito` `MockWebServer` `Crashlytics` `testing-debugging` `mobile` `ai-recommended`
