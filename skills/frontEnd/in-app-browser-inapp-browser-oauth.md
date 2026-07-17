---
name: "인앱브라우저 소셜 로그인 대응 (In-App Browser OAuth Escape)"
description: "카카오톡·인스타그램·당근·네이버 등 메신저/SNS 인앱브라우저(WebView)에서 Google·GitHub 등 소셜 로그인(OAuth)이 차단되는 문제(403 disallowed_useragent)와, 사용자를 외부 브라우저(Chrome/Safari)로 탈출시키는 표준. 소셜 로그인·회원가입을 구현하거나, 카톡·SNS 로 링크를 공유해 유입되는 웹 서비스를 만들 때 읽는다. 서버·OAuth 설정으로는 해결 불가하며 외부 브라우저 유도만이 답이다. 키워드: in-app browser, webview, kakaotalk, 카카오톡, OAuth, social login, disallowed_useragent, intent, 외부 브라우저, navigator.userAgent, openExternal."
---

# 인앱브라우저 소셜 로그인 대응 (In-App Browser OAuth Escape)

**ID:** `SKL-INAPP-BROWSER-OAUTH`  
**범위(Scope):** AI Recommended  
**우선순위:** High  
**적용 조건:** 카카오톡·인스타그램·당근·네이버 등 메신저/SNS 인앱브라우저(WebView)에서 Google·GitHub 등 소셜 로그인(OAuth)이 차단되는 문제(403 disallowed_useragent)와, 사용자를 외부 브라우저(Chrome/Safari)로 탈출시키는 표준. 소셜 로그인·회원가입을 구현하거나, 카톡·SNS 로 링크를 공유해 유입되는 웹 서비스를 만들 때 읽는다. 서버·OAuth 설정으로는 해결 불가하며 외부 브라우저 유도만이 답이다. 키워드: in-app browser, webview, kakaotalk, 카카오톡, OAuth, social login, disallowed_useragent, intent, 외부 브라우저, navigator.userAgent, openExternal.

---

## 지시사항 (Instructions)

1. 소셜 로그인 진입 화면은 먼저 인앱브라우저(WebView)를 UA 시그니처로 감지한다: 카카오톡·인스타·페북·네이버·라인·당근 등. 감지 없이 OAuth 를 그대로 시도하면 100% 403(disallowed_useragent)로 막힌다.
2. 인앱브라우저가 감지되면 OAuth 버튼을 눌러도 시도하지 말고 외부 브라우저 유도로 전환한다: Google 은 임베디드 WebView 로그인을 정책으로 차단하므로 재시도·서버 설정·OAuth 파라미터로 우회 불가하다. 외부 브라우저로 여는 것만이 유일한 해결이다.
3. 탈출 수단은 OS·앱별로 분기한다: Android 는 intent:// 스킴으로 Chrome 강제(미설치 시 browser_fallback_url), iOS 카카오톡은 kakaotalk://web/openExternal 스킴. iOS 비카카오(인스타·페북 등)는 프로그래밍적 탈출 수단이 없어 '외부 브라우저로 열기' 안내 + 현재 URL 복사로 대응한다.
4. 자동 탈출은 세션당 1회로 제한한다(sessionStorage 플래그): 탈출이 실패한 WebView 에서 재진입 시 무한 리다이렉트·화면 깜빡임을 막는다. 자동 탈출이 무동작이어도 수동 '외부 브라우저로 열기' 배너를 항상 함께 노출해 폴백을 보장한다.
5. 감지 시그니처는 명백한 메신저/SNS in-app WebView 만 특정적으로 매칭한다: 일반 Chrome·Safari·삼성인터넷·네이버웨일 같은 독립 브라우저는 절대 감지하지 않는다. 오탐 시 정상 사용자가 엉뚱하게 리다이렉트되는 회귀가 생긴다.
6. 탈출 대상 URL 은 http(s) 절대 URL 만 허용하고 현재 페이지의 쿼리(redirect 등)를 보존한다: 스킴 인젝션을 막고, 외부 브라우저에서 로그인 후 원래 딥링크로 복귀되게 한다.
7. 시그니처 열거만으로는 반드시 샌다(실사고: 당근이 UA 토큰 없이 표준 WebView 로 열림): Android 는 UA 의 표준 \"; wv)\" 토큰을 제네릭 폴백으로 감지하라 — 독립 브라우저에는 절대 없고 구글 403 이 차단하는 집합과 정확히 일치해 오탐 없이 무명 인앱까지 커버한다. 구체 시그니처를 앞에, 제네릭을 마지막에 둬 식별자 세분화를 유지한다.

## 태그

`in-app browser` `inapp` `webview` `kakaotalk` `카카오톡` `당근` `oauth` `social login` `disallowed_useragent` `intent` `openExternal` `navigator.userAgent` `userAgent` `Instagram` `FBAN` `external browser` `inapp-browser-oauth` `frontEnd` `ai-recommended`
