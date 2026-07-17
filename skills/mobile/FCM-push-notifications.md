---
name: "모바일 푸시 알림 (Push Notifications)"
description: "iOS APNs와 Android FCM을 같은 멘탈 모델로 다루는 푸시 알림 표준. 푸시를 새로 붙이거나 권한·토큰 수명주기·payload·딥링크·silent push를 정할 때 읽는다. 키워드: FCM, FirebaseMessaging, APNs, UNNotification, registerForRemoteNotifications, FirebaseMessagingService, NotificationChannel, deeplink, silent push."
---

# 모바일 푸시 알림 (Push Notifications)

**ID:** `SKL-PUSH-NOTIFICATIONS`  
**범위(Scope):** AI Recommended  
**우선순위:** High  
**적용 조건:** iOS APNs와 Android FCM을 같은 멘탈 모델로 다루는 푸시 알림 표준. 푸시를 새로 붙이거나 권한·토큰 수명주기·payload·딥링크·silent push를 정할 때 읽는다. 키워드: FCM, FirebaseMessaging, APNs, UNNotification, registerForRemoteNotifications, FirebaseMessagingService, NotificationChannel, deeplink, silent push.

---

## 지시사항 (Instructions)

1. 푸시는 iOS APNs·Android FCM을 공통 모델로 다루고, 백엔드 발송 채널은 FCM으로 일원화한다.
2. 알림 권한을 요청하고 디바이스 토큰 수명주기를 서버와 동기화한다: 변경 시에만 전송한다.
3. payload에 딥링크 경로를 담아 알림 탭 시 화면으로 이동한다.
4. Android 8.0+는 알림 발송 전에 NotificationChannel을 등록한다.
5. 데이터 동기화는 silent push로 처리한다.

## 태그

`FCM` `FirebaseMessaging` `APNs` `UNNotification` `registerForRemoteNotifications` `FirebaseMessagingService` `NotificationChannel` `deeplink` `silent push` `push-notifications` `mobile` `ai-recommended`
