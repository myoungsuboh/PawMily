# SVC-01 모바일 앱 프론트엔드 — 미구현 (플랫폼 제약)

> **상태: 구현하지 않음.** 사용자 확인을 거친 결정입니다 — [`_workspace/decisions.md` DEC-03](../../_workspace/decisions.md) 참조.

## 왜 비어 있나요?

`3_architecture.md` §2 는 SVC-01 을 **Native (iOS/Android)** 로 명시합니다.
이 저장소는 Windows 11 환경에서 구현되었고, 다음 두 가지 이유로 네이티브 앱을 만들지 않았습니다.

1. **iOS 는 물리적으로 불가능합니다.** iOS 앱 빌드는 Xcode 를 요구하고 Xcode 는 macOS 에서만 동작합니다.
   추가 도구 설치로 우회할 수 있는 문제가 아닙니다.
2. **모바일 웹이 동일한 범위를 커버합니다.** `3_architecture.md` §2 기준
   SVC-01 과 SVC-02(모바일 웹)의 `CONNECTS_TO` 목록이 완전히 동일합니다 — 8개 백엔드 서비스 전부.
   16개 화면 전체가 [`FE/web`](../web) 에 구현되어 있으며, iPhone·Android 브라우저 양쪽에서 동작합니다.

## 기능 손실이 있나요?

한 가지 있습니다. **화면이 꺼진 상태의 백그라운드 산책 경로 추적**입니다.

- 설계상 Phase 9 는 Android `ForegroundService` 로 산책 경로를 기록하도록 되어 있습니다.
- 모바일 웹은 브라우저 `Geolocation.watchPosition()` 으로 구현했습니다.
- POL-13("산책 경로 기록은 산책 시작·종료 버튼을 눌렀을 때만 활성화되어야 한다")과
  story_04_5 의 요구사항은 충족하지만, 앱이 화면 밖으로 나가면 추적이 중단될 수 있습니다.

## 나중에 추가하려면

1. **Android** — Windows 에서도 가능합니다. Android SDK 설치 후 이 디렉토리에 Kotlin 프로젝트를 만들고
   `skills/mobile/` 규칙(`build.gradle-project-structure.md`, `ForegroundService-*`, `ActivityCompat-*`,
   `FCM-push-notifications.md`)을 따르면 됩니다.
2. **iOS** — macOS + Xcode 가 필요합니다.

두 경우 모두 백엔드는 그대로 재사용합니다. API 계약은 `1_spack.md` §1 에 있고,
모든 백엔드가 `bearer` 인증을 쓰므로 (`3_architecture.md` §4 Connection Map)
[`FE/web/src/api`](../web/src/api) 의 호출 패턴을 그대로 옮기면 됩니다.
