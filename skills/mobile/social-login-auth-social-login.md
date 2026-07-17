---
name: "모바일 소셜 로그인 (Social Login)"
description: "Sign in with Apple·Google Sign-In·카카오 로그인을 iOS/Android에서 일관되게 구현하는 표준. ID 토큰 → 백엔드 검증 → 자체 JWT 교환 흐름과 URL 스킴 설정을 통일할 때 읽는다. 키워드: social login, GoogleSignIn, AppleIDProvider, oauth, FirebaseAuth, AuthCredential, IdToken, Credential Manager, 카카오."
---

# 모바일 소셜 로그인 (Social Login)

**ID:** `SKL-AUTH-SOCIAL-LOGIN`  
**범위(Scope):** AI Recommended  
**우선순위:** High  
**적용 조건:** Sign in with Apple·Google Sign-In·카카오 로그인을 iOS/Android에서 일관되게 구현하는 표준. ID 토큰 → 백엔드 검증 → 자체 JWT 교환 흐름과 URL 스킴 설정을 통일할 때 읽는다. 키워드: social login, GoogleSignIn, AppleIDProvider, oauth, FirebaseAuth, AuthCredential, IdToken, Credential Manager, 카카오.

---

## 지시사항 (Instructions)

1. 소셜 로그인은 Provider의 ID 토큰을 받아 백엔드에서 서명 검증한다: 공급자 토큰을 우리 API 인증에 그대로 쓰면 보안·만료·갱신이 깨진다.
2. 검증 후 자체 JWT(access + refresh)로 교환해 앱 세션을 관리한다.
3. Apple·Google·카카오 로그인을 공통 흐름으로 추상화한다 (Provider 무관).
4. URL 스킴과 리다이렉트 설정을 플랫폼별로 등록한다.
5. Android의 Apple 로그인은 네이티브 SDK가 없어 Firebase Auth를 경유한다.

## 태그

`social login` `GoogleSignIn` `AppleIDProvider` `oauth` `FirebaseAuth` `AuthCredential` `IdToken` `Credential Manager` `카카오` `auth-social-login` `mobile` `ai-recommended`
