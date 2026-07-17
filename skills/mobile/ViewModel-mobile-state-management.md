---
name: "모바일 상태 관리 표준"
description: "SwiftUI의 @Published/@Observable와 Android Compose의 StateFlow를 같은 멘탈 모델로 다루기 위한 가이드. UiState 단일 객체·단방향 데이터 흐름·화면 회전/재구성 생존 규칙을 통일한다. 화면 ViewModel·상태 구조를 설계하거나 회전·일회성 이벤트·전역 상태를 다룰 때 읽는다. 키워드: ViewModel, StateFlow, LiveData, MutableStateFlow, @State, ObservableObject, @Observable, remember, Combine, UiState, UDF."
---

# 모바일 상태 관리 표준

**ID:** `SKL-MOBILE-STATE-MANAGEMENT`  
**범위(Scope):** AI Recommended  
**우선순위:** High  
**적용 조건:** SwiftUI의 @Published/@Observable와 Android Compose의 StateFlow를 같은 멘탈 모델로 다루기 위한 가이드. UiState 단일 객체·단방향 데이터 흐름·화면 회전/재구성 생존 규칙을 통일한다. 화면 ViewModel·상태 구조를 설계하거나 회전·일회성 이벤트·전역 상태를 다룰 때 읽는다. 키워드: ViewModel, StateFlow, LiveData, MutableStateFlow, @State, ObservableObject, @Observable, remember, Combine, UiState, UDF.

---

## 지시사항 (Instructions)

1. 화면 상태는 UiState 단일 객체로 모델링한다.
2. 단방향 데이터 흐름(이벤트 → 상태 → 뷰)을 지킨다.
3. iOS 는 @Observable/@Published, Android 는 StateFlow 로 상태를 노출한다.
4. 회전·프로세스 종료에 대비해 상태 생존 규칙을 적용한다.
5. 로딩·성공·에러 상태를 명시적으로 구분한다.

## 태그

`ViewModel` `StateFlow` `LiveData` `MutableStateFlow` `@State` `ObservableObject` `@Observable` `remember` `Combine` `UiState` `UDF` `mobile-state-management` `mobile` `ai-recommended`
