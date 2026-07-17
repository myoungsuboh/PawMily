---
name: "앱 사이즈 & 성능 최적화"
description: "모바일 앱의 바이너리 크기·시작 시간(콜드 스타트)·메모리·배터리·프레임(60fps) 최적화의 범용 표준: iOS·Android 어느 한쪽에 종속되지 않는 공통 개념. 측정 우선, 무거운 작업의 지연·백그라운드 이동, 미사용 코드·리소스 제거, 리스트·이미지 재활용·다운샘플링. 앱이 무겁거나 느릴 때, 출시 전 성능을 점검·프로파일링할 때 읽는다. 키워드: performance, app-size, cold-start, fps, memory, battery, profiling, code-shrinking, app-thinning, app-bundle, lazy-init."
---

# 앱 사이즈 & 성능 최적화

**ID:** `SKL-APP-PERFORMANCE`  
**범위(Scope):** AI Recommended  
**우선순위:** High  
**적용 조건:** 모바일 앱의 바이너리 크기·시작 시간(콜드 스타트)·메모리·배터리·프레임(60fps) 최적화의 범용 표준: iOS·Android 어느 한쪽에 종속되지 않는 공통 개념. 측정 우선, 무거운 작업의 지연·백그라운드 이동, 미사용 코드·리소스 제거, 리스트·이미지 재활용·다운샘플링. 앱이 무겁거나 느릴 때, 출시 전 성능을 점검·프로파일링할 때 읽는다. 키워드: performance, app-size, cold-start, fps, memory, battery, profiling, code-shrinking, app-thinning, app-bundle, lazy-init.

---

## 지시사항 (Instructions)

1. 측정 먼저, 추측 금지: 최적화는 프로파일러로 병목을 확인한 뒤에 한다. 측정 없이 손대지 않는다. (시작 시간·메모리·프레임·배터리를 각각 측정한다.)
2. 시작 시간(콜드 스타트)을 최우선으로: 프로세스 생성 → 앱 초기화 → 첫 화면 렌더까지를 측정하고, 시작 경로의 무거운 초기화는 지연(lazy)·백그라운드·온디맨드로 옮긴다.
3. 메인(UI) 스레드를 비운다: 디코딩·파싱·I/O·암호화 등 무거운 작업을 UI 스레드에서 빼서 프레임 예산(60fps ≈ 16ms/frame)을 지킨다.
4. 바이너리 크기를 줄인다: 미사용 코드·리소스를 제거하고(코드 축소·난독화), 기기별로 필요한 것만 내려받게 하며(앱 번들/슬라이싱), 이미지는 효율적 포맷·해상도로 줄인다.
5. 메모리를 한정한다: 리스트는 뷰를 재활용하고, 이미지는 표시 크기에 맞게 다운샘플링하며, 누수를 프로파일러로 점검한다.
6. 배터리를 아낀다: 백그라운드 위치·네트워크 폴링·웨이크업을 최소화하고, 작업을 배치·지연·합치기로 처리한다.
7. 공통 개념 우선, 도구는 매핑: 원칙은 플랫폼 중립으로 정하고, 실제 도구(예: iOS Instruments·App Thinning, Android Profiler·R8/App Bundle)는 그 개념의 구현으로 본다.

## 태그

`performance` `app-size` `cold-start` `fps` `memory` `battery` `profiling` `code-shrinking` `app-thinning` `app-bundle` `lazy-init` `proguard` `app-performance` `mobile` `ai-recommended`
