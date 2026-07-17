---
name: "Android Foreground Service & 백그라운드 위치"
description: "화면이 꺼져도 GPS 트래킹을 유지하는 Foreground Service 구현 표준. Android 14+ 권한·영구 알림·Doze 대응·Play Store 백그라운드 위치 정당화 패키지를 다룰 때 읽는다. 키워드: ForegroundService, startForeground, NotificationChannel, START_STICKY, FOREGROUND_SERVICE, background-geolocation."
---

# Android Foreground Service & 백그라운드 위치

**ID:** `SKL-FOREGROUND-SERVICE-ANDROID`  
**범위(Scope):** AI Recommended  
**우선순위:** High  
**적용 조건:** 화면이 꺼져도 GPS 트래킹을 유지하는 Foreground Service 구현 표준. Android 14+ 권한·영구 알림·Doze 대응·Play Store 백그라운드 위치 정당화 패키지를 다룰 때 읽는다. 키워드: ForegroundService, startForeground, NotificationChannel, START_STICKY, FOREGROUND_SERVICE, background-geolocation.

---

## 지시사항 (Instructions)

1. 화면이 꺼져도 GPS를 유지하려면 Foreground Service로 실행한다.
2. Android 14+는 foregroundServiceType=location 권한을 선언한다.
3. 실시간 메트릭을 보여주는 영구 알림(ongoing=true)을 띄운다.
4. Doze 모드 대응으로 위치 갱신 주기를 조정하고 진행 데이터를 백업한다.
5. Play Store 백그라운드 위치 정당화 패키지를 제출한다.

## 태그

`ForegroundService` `startForeground` `NotificationChannel` `START_STICKY` `FOREGROUND_SERVICE` `background-geolocation` `foreground-service-android` `mobile` `ai-recommended`
