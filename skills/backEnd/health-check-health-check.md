---
name: "헬스체크 & 그레이스풀 셧다운 (Health Check & Graceful Shutdown)"
description: "서비스의 생존(liveness)·트래픽 수용 준비(readiness)를 구분해 노출하고, 종료 시 진행 중 요청을 드레인하는 스택 중립 운영 표준: liveness/readiness 분리, 의존성 반영, 그레이스풀 셧다운, 느린 기동(startup) 분리. 헬스 엔드포인트를 만들거나, 무중단 배포·오토스케일·컨테이너 프로브를 설정하거나, 종료 중 요청이 끊길 때 읽는다. 키워드: health-check, liveness, readiness, startup-probe, graceful-shutdown, SIGTERM, drain, zero-downtime."
---

# 헬스체크 & 그레이스풀 셧다운 (Health Check & Graceful Shutdown)

**ID:** `SKL-HEALTH-CHECK`  
**범위(Scope):** AI Recommended  
**우선순위:** High  
**적용 조건:** 서비스의 생존(liveness)·트래픽 수용 준비(readiness)를 구분해 노출하고, 종료 시 진행 중 요청을 드레인하는 스택 중립 운영 표준: liveness/readiness 분리, 의존성 반영, 그레이스풀 셧다운, 느린 기동(startup) 분리. 헬스 엔드포인트를 만들거나, 무중단 배포·오토스케일·컨테이너 프로브를 설정하거나, 종료 중 요청이 끊길 때 읽는다. 키워드: health-check, liveness, readiness, startup-probe, graceful-shutdown, SIGTERM, drain, zero-downtime.

---

## 지시사항 (Instructions)

1. liveness ≠ readiness: liveness는 '프로세스가 살아 있나(아니면 재시작)', readiness는 '트래픽을 받을 준비가 됐나(아니면 LB에서 제외)'. 섞으면 안 된다.
2. liveness는 단순하게: 외부 의존성을 넣지 않는다. DB·캐시 장애로 liveness가 깨지면 정상 인스턴스가 무한 재시작된다.
3. readiness는 필수 의존성을 반영하되 가볍게: 트래픽을 받으려면 꼭 필요한 의존(DB 등)이 끊기면 not-ready로 트래픽을 차단한다. 단, 체크는 가볍고 타임아웃·캐시를 둔다.
4. 그레이스풀 셧다운: 종료 신호(SIGTERM)를 받으면 즉시 죽지 말고: readiness off → 새 요청 차단 → 진행 중 요청 드레인 → 연결 정리 → 종료.
5. 느린 기동은 분리한다: 초기화가 오래 걸리면 startup 단계로 분리해, 기동 중을 liveness 실패로 오판해 죽이지 않게 한다.
6. 헬스 응답의 정보 노출에 주의: 상세 의존성·버전·내부 주소는 인증/내부망에만. 외부 공개 프로브는 최소 정보만.

## 태그

`health-check` `liveness` `readiness` `startup-probe` `graceful-shutdown` `SIGTERM` `drain` `zero-downtime` `backEnd` `ai-recommended`
