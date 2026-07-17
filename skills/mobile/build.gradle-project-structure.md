---
name: "모바일 프로젝트 구조 설계 (iOS/Android 공통 멘탈 모델)"
description: "네이티브 iOS(SwiftUI)와 Android(Compose)를 같은 멘탈 모델로 평행하게 잡는 디렉토리 구조 표준. 새 앱을 시작하거나 폴더 구조·모듈 분리를 정할 때, 화면·기능 위치를 양 플랫폼에서 일치시킬 때 읽는다. 키워드: build.gradle, Podfile, Package.swift, settings.gradle, AndroidManifest.xml, feature-first, layer, 모듈화."
---

# 모바일 프로젝트 구조 설계 (iOS/Android 공통 멘탈 모델)

**ID:** `SKL-PROJECT-STRUCTURE`  
**범위(Scope):** AI Recommended  
**우선순위:** High  
**적용 조건:** 네이티브 iOS(SwiftUI)와 Android(Compose)를 같은 멘탈 모델로 평행하게 잡는 디렉토리 구조 표준. 새 앱을 시작하거나 폴더 구조·모듈 분리를 정할 때, 화면·기능 위치를 양 플랫폼에서 일치시킬 때 읽는다. 키워드: build.gradle, Podfile, Package.swift, settings.gradle, AndroidManifest.xml, feature-first, layer, 모듈화.

---

## 지시사항 (Instructions)

1. 디렉토리는 기능 우선(Feature-first) + 레이어 구조로 잡는다.
2. iOS와 Android를 평행한 폴더 구조로 유지한다: Feature 이름을 양 플랫폼에서 동일하게 맞춘다.
3. 한 Feature 폴더에 화면·상태·데이터 계층을 함께 둬 자기 완결성을 지킨다.
4. 의존 방향은 항상 Features → Core. Core는 Feature를 모른다(역방향 import 금지).
5. 앱이 커지면 Feature 단위로 모듈을 분리한다.
6. 공통 로직을 한 화면에 몰아넣거나 모호한 폴더에 섞는 안티패턴을 피한다.

## 태그

`build.gradle` `Podfile` `Package.swift` `settings.gradle` `AndroidManifest.xml` `feature-first` `layer` `모듈화` `project-structure` `mobile` `ai-recommended`
