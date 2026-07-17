---
name: "백엔드 보안 및 인증 처리"
description: "JWT 토큰 기반 인증·Spring Security 설정·JwtAuthenticationFilter 실코드·CORS·Refresh 토큰 회전 재발급·TLS/OAuth2 연동·감사 로그 표준. 백엔드 인증/인가를 구현하거나 보안 정책(CORS·토큰 저장·TLS·원격제어 차단)을 정할 때 읽는다. 키워드: spring-security, SecurityFilterChain, @PreAuthorize, @PostAuthorize, BCrypt, PasswordEncoder, AuthenticationManager, CORS, JWT, Refresh Token."
---

# 백엔드 보안 및 인증 처리

**ID:** `SKL-SECURITY-BACKEND`  
**범위(Scope):** AI Recommended  
**우선순위:** High  
**적용 조건:** JWT 토큰 기반 인증·Spring Security 설정·JwtAuthenticationFilter 실코드·CORS·Refresh 토큰 회전 재발급·TLS/OAuth2 연동·감사 로그 표준. 백엔드 인증/인가를 구현하거나 보안 정책(CORS·토큰 저장·TLS·원격제어 차단)을 정할 때 읽는다. 키워드: spring-security, SecurityFilterChain, @PreAuthorize, @PostAuthorize, BCrypt, PasswordEncoder, AuthenticationManager, CORS, JWT, Refresh Token.

---

## 지시사항 (Instructions)

1. 인증은 JWT 토큰 기반으로 하고 JwtAuthenticationFilter 에서 토큰을 검증한다.
2. Spring Security 설정에 CORS 허용 출처를 명시하고 와일드카드를 금지한다.
3. 리프레시 토큰은 회전(rotation) 방식으로 재발급한다.
4. 외부 시스템 연동은 OAuth 2.0 과 TLS 통신을 강제한다.
5. 권한 변경 등 보안 이벤트는 감사 로그에 기록한다.

## 태그

`spring-security` `SecurityFilterChain` `@PreAuthorize` `@PostAuthorize` `BCrypt` `PasswordEncoder` `AuthenticationManager` `CORS` `JWT` `Refresh Token` `security-backend` `security` `ai-recommended`
