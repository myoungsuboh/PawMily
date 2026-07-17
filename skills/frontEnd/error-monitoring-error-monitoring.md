---
name: "에러 모니터링 (Error Monitoring)"
description: "프런트엔드 에러 수집의 범용 표준: 에러 수집 도구 도입, 소스맵 업로드(비공개), 릴리스·환경 태깅, 컨텍스트·사용자 영향 식별, PII 마스킹, 환경별 샘플링, 알림 임계. 특정 도구/프레임워크에 무관하다. 프런트엔드에 에러 모니터링을 붙이거나 정비할 때, 무엇을 수집/제외할지·소스맵·샘플링·PII 처리를 정할 때 읽는다. 키워드: error monitoring, crash reporting, sourcemap, release tagging, environment, breadcrumb, sampling, PII scrub, capture, alert threshold."
---

# 에러 모니터링 (Error Monitoring)

**ID:** `SKL-ERROR-MONITORING`  
**범위(Scope):** AI Recommended  
**우선순위:** High  
**적용 조건:** 프런트엔드 에러 수집의 범용 표준: 에러 수집 도구 도입, 소스맵 업로드(비공개), 릴리스·환경 태깅, 컨텍스트·사용자 영향 식별, PII 마스킹, 환경별 샘플링, 알림 임계. 특정 도구/프레임워크에 무관하다. 프런트엔드에 에러 모니터링을 붙이거나 정비할 때, 무엇을 수집/제외할지·소스맵·샘플링·PII 처리를 정할 때 읽는다. 키워드: error monitoring, crash reporting, sourcemap, release tagging, environment, breadcrumb, sampling, PII scrub, capture, alert threshold.

---

## 지시사항 (Instructions)

1. 에러를 잃지 않는다(전역 수집): 처리되지 않은 예외·거부된 Promise·렌더링 오류를 전역에서 한 번에 가로채, 어떤 코드 경로에서 터져도 누락 없이 수집한다. console.error만 찍고 끝내거나 try/catch로 삼켜 silent fail로 두지 않는다.
2. 신호와 잡음을 가른다: 모든 오류를 다 보내지 않는다. 사용자가 손쓸 수 없는 진짜 결함(서버 오류·네트워크 장애·예기치 못한 예외)만 수집하고, 정상 흐름의 일부인 오류(입력 검증 실패 같은 4xx류)는 제외해 잡음 폭증을 막는다.
3. 릴리스·환경을 태깅한다: 모든 이벤트에 어느 버전(release)·어느 환경(dev/staging/prod)에서 났는지 붙여, 회귀가 어느 배포에서 시작됐는지 추적 가능하게 한다.
4. 소스맵으로 원본 위치를 복원하되 공개하지 않는다: 압축/난독화된 스택트레이스를 원본 소스 위치로 되돌릴 소스맵을 수집 도구에만 올린다. 소스맵을 공개 배포물에 함께 내보내지 않는다(원본 코드 노출).
5. 컨텍스트와 사용자 영향을 남긴다: 에러 직전의 사용자 행동 자취(breadcrumb), 발생 화면/경로, 익명 사용자 식별자를 함께 남겨 재현과 영향 범위(몇 명에게, 어느 화면에서) 파악을 돕는다.
6. PII는 전송 전에 제거한다: 개인식별정보·비밀값(이메일·비밀번호·토큰·주민번호 등)을 사용자 컨텍스트나 페이로드에 넣지 않고, 전송 직전 훅에서 마스킹/삭제한다. 상세 기준은 별도 스킬(privacy-pii)을 따른다.
7. 환경별로 샘플링한다: 환경마다 수집·트레이싱 비율을 다르게 둔다. 개발 환경은 보통 비활성화해 quota·잡음을 아끼고, 운영은 에러 영향에 맞춰 비율을 정한다.
8. 임계 기반으로 알린다: 모든 이벤트를 알림으로 흘리지 말고, 영향도(빈도·사용자 수·신규 회귀 여부) 임계를 넘을 때만 알려 알림 피로를 막는다. 운영 관측 전반은 observability 스킬과 함께 본다.

## 태그

`error monitoring` `crash reporting` `sourcemap` `release tagging` `environment` `breadcrumb` `sampling` `PII scrub` `capture` `alert threshold` `Sentry` `captureException` `captureMessage` `@sentry/vue` `errorHandler` `errorBoundary` `error-monitoring` `frontEnd` `ai-recommended`
