---
name: "iOS SwiftUI 플랫폼 기본 (인덱스)"
description: "iOS 앱 개발의 Swift 언어·Xcode/SwiftPM 설정·상태 매크로·DI·Info.plist 등 iOS-only 기초 표준. 신규 iOS 프로젝트를 세팅하거나 iOS 고유 설정·컨벤션을 정할 때 읽는다. 화면 구조·상태·네트워킹·권한 등 Android 공통 패턴은 전용 스킬로 위임한다. 키워드: SwiftUI, @State, @Binding, @ObservedObject, @StateObject, @Observable, View, Combine, publisher, SPM, xcconfig."
---

# iOS SwiftUI 플랫폼 기본 (인덱스)

**ID:** `SKL-IOS-SWIFTUI`  
**범위(Scope):** AI Recommended  
**우선순위:** High  
**적용 조건:** iOS 앱 개발의 Swift 언어·Xcode/SwiftPM 설정·상태 매크로·DI·Info.plist 등 iOS-only 기초 표준. 신규 iOS 프로젝트를 세팅하거나 iOS 고유 설정·컨벤션을 정할 때 읽는다. 화면 구조·상태·네트워킹·권한 등 Android 공통 패턴은 전용 스킬로 위임한다. 키워드: SwiftUI, @State, @Binding, @ObservedObject, @StateObject, @Observable, View, Combine, publisher, SPM, xcconfig.

---

## 지시사항 (Instructions)

1. iOS 앱은 Swift + SwiftUI 로 작성한다.
2. 상태는 @Observable 매크로(iOS 17+) 기준으로 모델링하되, 한 프로젝트에서는 한 방식만 쓴다.
3. 의존성은 앱 진입점에서 주입한다.
4. 패키지는 Swift Package Manager 로 관리한다.
5. Info.plist 권한 사유와 Capabilities 설정을 빠뜨리지 않는다.

## 태그

`SwiftUI` `@State` `@Binding` `@ObservedObject` `@StateObject` `@Observable` `View` `Combine` `publisher` `SPM` `xcconfig` `ios-swiftui` `mobile` `ai-recommended`
