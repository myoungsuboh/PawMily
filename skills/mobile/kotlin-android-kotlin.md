---
name: "Android Kotlin/Compose 플랫폼 기본 (인덱스)"
description: "Android 앱 개발의 Kotlin 언어/Jetpack Compose 빌드 시스템/Hilt/ProGuard 등 Android-only 사항을 다룬다. 새 Android 프로젝트를 세팅하거나 빌드 변형·DI·릴리즈 난독화를 정할 때 읽는다. 화면 구조·상태관리·네트워킹·권한 등 iOS와 공통되는 패턴은 전용 스킬로 위임한다. 키워드: kotlin, Activity, Fragment, ViewModel, Compose, @Composable, lifecycle, Hilt, ProGuard, R8, KSP, build variants."
---

# Android Kotlin/Compose 플랫폼 기본 (인덱스)

**ID:** `SKL-ANDROID-KOTLIN`  
**범위(Scope):** AI Recommended  
**우선순위:** High  
**적용 조건:** Android 앱 개발의 Kotlin 언어/Jetpack Compose 빌드 시스템/Hilt/ProGuard 등 Android-only 사항을 다룬다. 새 Android 프로젝트를 세팅하거나 빌드 변형·DI·릴리즈 난독화를 정할 때 읽는다. 화면 구조·상태관리·네트워킹·권한 등 iOS와 공통되는 패턴은 전용 스킬로 위임한다. 키워드: kotlin, Activity, Fragment, ViewModel, Compose, @Composable, lifecycle, Hilt, ProGuard, R8, KSP, build variants.

---

## 지시사항 (Instructions)

1. Android 앱은 Kotlin + Jetpack Compose로 작성한다.
2. 의존성 주입은 Hilt로 구성하고 Application 진입점에 @HiltAndroidApp을 단다.
3. 화면은 단일 Activity + Compose NavHost 패턴으로 구성한다.
4. 빌드 변형(Build Variants)으로 dev·staging·prod 환경을 분리한다.
5. 릴리즈 빌드는 R8/ProGuard 규칙으로 난독화·축소한다.
6. 이 파일은 Android-only 토픽만 다루며, 공통 패턴은 전용 스킬로 위임한다.

## 태그

`kotlin` `Activity` `Fragment` `ViewModel` `Compose` `@Composable` `lifecycle` `Hilt` `ProGuard` `R8` `KSP` `build variants` `android-kotlin` `mobile` `ai-recommended`
