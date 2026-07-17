---
name: "모바일 네트워킹/API 통신 표준"
description: "iOS URLSession + async/await와 Android Retrofit + Coroutine을 같은 멘탈 모델로 다루는 가이드. 공통 DTO 규약·에러 처리·인증 토큰 갱신·타임아웃·재시도·환경 분리·로깅 보안을 통일할 때 읽는다. 키워드: ktor, retrofit, okhttp, URLSession, @GET, @POST, HttpClient, async/await."
---

# 모바일 네트워킹/API 통신 표준

**ID:** `SKL-NETWORKING-API`  
**범위(Scope):** AI Recommended  
**우선순위:** High  
**적용 조건:** iOS URLSession + async/await와 Android Retrofit + Coroutine을 같은 멘탈 모델로 다루는 가이드. 공통 DTO 규약·에러 처리·인증 토큰 갱신·타임아웃·재시도·환경 분리·로깅 보안을 통일할 때 읽는다. 키워드: ktor, retrofit, okhttp, URLSession, @GET, @POST, HttpClient, async/await.

---

## 지시사항 (Instructions)

1. 네트워킹은 iOS URLSession · Android Retrofit으로 계층을 분리한다.
2. 서버 DTO와 도메인 모델을 분리해 매핑한다.
3. 공통 에러 응답 포맷을 정의해 양 플랫폼에서 동일하게 처리한다.
4. 401 응답 시 토큰을 갱신하고 원요청을 재시도한다.
5. 타임아웃과 재시도 규칙을 통일한다.

## 태그

`ktor` `retrofit` `okhttp` `URLSession` `@GET` `@POST` `HttpClient` `async/await` `networking-api` `mobile` `ai-recommended`
