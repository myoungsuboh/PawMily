---
name: "모바일 반응형/디바이스 호환 설계"
description: "iPhone SE부터 iPad Pro, 소형 안드로이드부터 폴더블·태블릿까지 한 코드로 깨지지 않게 만드는 반응형 표준. 새 화면을 잡거나 Safe Area·회전·키보드·노치·다크모드·폰트 스케일을 정할 때, 출시 전 디바이스 호환을 점검할 때 읽는다. 키워드: WindowMetrics, sizeClass, GeometryReader, BoxWithConstraints, Configuration, Safe Area, edge-to-edge, Dynamic Type."
---

# 모바일 반응형/디바이스 호환 설계

**ID:** `SKL-RESPONSIVE-DEVICE`  
**범위(Scope):** AI Recommended  
**우선순위:** High  
**적용 조건:** iPhone SE부터 iPad Pro, 소형 안드로이드부터 폴더블·태블릿까지 한 코드로 깨지지 않게 만드는 반응형 표준. 새 화면을 잡거나 Safe Area·회전·키보드·노치·다크모드·폰트 스케일을 정할 때, 출시 전 디바이스 호환을 점검할 때 읽는다. 키워드: WindowMetrics, sizeClass, GeometryReader, BoxWithConstraints, Configuration, Safe Area, edge-to-edge, Dynamic Type.

---

## 지시사항 (Instructions)

1. 지원 기기 범위를 먼저 정하고 레이아웃을 설계한다: '모든 기기 지원'은 사실상 무리.
2. 노치·펀치홀·제스처 영역은 Safe Area로 회피한다.
3. 키보드가 입력 필드를 가리지 않게 회피 처리한다.
4. 소형 폰과 태블릿·폴더블은 화면 크기(sizeClass/WindowSizeClass)로 분기한다.
5. 회전과 다크 모드 변화에 대응한다.
6. 사용자 폰트 스케일(Dynamic Type / Font Scale)을 무시하지 않는다.

## 태그

`WindowMetrics` `sizeClass` `GeometryReader` `BoxWithConstraints` `Configuration` `Safe Area` `edge-to-edge` `Dynamic Type` `responsive-device` `mobile` `ai-recommended`
