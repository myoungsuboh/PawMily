---
name: "모바일 권한/프라이버시 런타임 처리"
description: "카메라·위치·알림·사진·마이크 등 런타임 권한을 iOS/Android에서 일관되게 요청·거부 처리하는 패턴. 권한을 요청하거나 거부·영구거부 복구 흐름·매니페스트/프라이버시 선언을 정할 때 읽는다. 키워드: ActivityCompat, requestPermissions, AVCaptureDevice, PHPhotoLibrary, ACCESS_FINE_LOCATION, POST_NOTIFICATIONS, Info.plist, PrivacyInfo."
---

# 모바일 권한/프라이버시 런타임 처리

**ID:** `SKL-PERMISSIONS-PRIVACY`  
**범위(Scope):** AI Recommended  
**우선순위:** High  
**적용 조건:** 카메라·위치·알림·사진·마이크 등 런타임 권한을 iOS/Android에서 일관되게 요청·거부 처리하는 패턴. 권한을 요청하거나 거부·영구거부 복구 흐름·매니페스트/프라이버시 선언을 정할 때 읽는다. 키워드: ActivityCompat, requestPermissions, AVCaptureDevice, PHPhotoLibrary, ACCESS_FINE_LOCATION, POST_NOTIFICATIONS, Info.plist, PrivacyInfo.

---

## 지시사항 (Instructions)

1. 런타임 권한은 사전 안내(rationale) → 시스템 요청의 2단계로 처리한다.
2. '허용 안 함'과 '다시 묻지 않음(영구거부)'을 구분해, 영구거부는 설정 화면으로 유도하는 복구 흐름을 제공한다.
3. 위치는 사용 중 허용을 먼저 받고 백그라운드를 단계적으로 요청한다.
4. Android 13+ 알림 권한과 사진 부분 접근(iOS Limited / Android Selected Photos)을 대응한다.
5. 권한 사유를 Info.plist · Manifest 에 구체적으로 선언하고, 프라이버시 폼은 실제 코드와 일치시킨다.

## 태그

`ActivityCompat` `requestPermissions` `AVCaptureDevice` `PHPhotoLibrary` `ACCESS_FINE_LOCATION` `POST_NOTIFICATIONS` `Info.plist` `PrivacyInfo` `permissions-privacy` `mobile` `ai-recommended`
