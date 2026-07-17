---
name: "딥링킹 & 유니버설 링크 (Deep Linking)"
description: "모바일 딥링크, 유니버설 링크(iOS)·앱 링크(Android), 디퍼드 딥링크 설정 표준. 외부 URL에서 앱 특정 화면으로 진입하는 경로를 만들거나 딥링크 라우팅·검증을 정할 때 읽는다. 키워드: deep-link, universal-link, app-link, url-scheme, deferred-deeplink, routing, applinks, assetlinks."
---

# 딥링킹 & 유니버설 링크 (Deep Linking)

**ID:** `SKL-DEEP-LINKING`  
**범위(Scope):** AI Recommended  
**우선순위:** High  
**적용 조건:** 모바일 딥링크, 유니버설 링크(iOS)·앱 링크(Android), 디퍼드 딥링크 설정 표준. 외부 URL에서 앱 특정 화면으로 진입하는 경로를 만들거나 딥링크 라우팅·검증을 정할 때 읽는다. 키워드: deep-link, universal-link, app-link, url-scheme, deferred-deeplink, routing, applinks, assetlinks.

---

## 지시사항 (Instructions)

1. 외부 URL에서 앱의 특정 화면으로 진입하는 경로는 Universal Links(iOS)·App Links(Android) 로 구현해 브라우저 우회 없이 앱을 연다.
2. 커스텀 URL 스킴(myapp://)은 폴백으로만 사용하고, 검증 가능한 https 링크를 우선한다.
3. 딥링크 라우팅은 중앙 라우터에서 파싱·검증하고, 인증이 필요한 경로는 로그인 후 원래 목적지로 복귀시킨다.
4. 앱 미설치 사용자를 위한 디퍼드 딥링크(설치 후 목적지 이동)를 설정한다.
5. 딥링크 파라미터는 신뢰하지 않고 검증한다: 악의적 링크로 인한 권한 상승·피싱을 방지한다.

## 태그

`deep-link` `universal-link` `app-link` `url-scheme` `deferred-deeplink` `routing` `applinks` `assetlinks` `deep-linking` `mobile` `ai-recommended`
