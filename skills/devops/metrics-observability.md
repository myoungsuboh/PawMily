---
name: "관측성: 운영 대시보드·SLO·메트릭 인프라"
description: "프로덕션 시스템을 관찰·진단하기 위한 운영 측면 표준: SLO 메트릭 수집과 임계치 알람, 메트릭/트레이스 수집 인프라, 외부 의존성 계측. 대시보드·알람·SLO·요청 추적 인프라를 구성할 때 읽는다. 키워드: metrics, SLO, alert, prometheus, opentelemetry, sentry, dashboard, tracing."
---

# 관측성: 운영 대시보드·SLO·메트릭 인프라

**ID:** `SKL-OBSERVABILITY`  
**범위(Scope):** AI Recommended  
**우선순위:** High  
**적용 조건:** 프로덕션 시스템을 관찰·진단하기 위한 운영 측면 표준: SLO 메트릭 수집과 임계치 알람, 메트릭/트레이스 수집 인프라, 외부 의존성 계측. 대시보드·알람·SLO·요청 추적 인프라를 구성할 때 읽는다. 키워드: metrics, SLO, alert, prometheus, opentelemetry, sentry, dashboard, tracing.

---

## 지시사항 (Instructions)

1. SLO(서비스 수준 목표) 기준 메트릭(응답 시간 p99·에러율·가용성)을 수집하고, 임계치 초과 시 알람을 발송한다.
2. 외부 의존성(DB·캐시·외부 API) 호출 시간과 에러율을 별도로 계측해 병목 지점을 식별한다.
3. 메트릭·트레이스 수집 인프라(Prometheus/OTel Collector 등)를 표준화하고, 수집 대상·보존 기간·샘플링을 운영 기준으로 정한다.
4. 애플리케이션 로그 자체의 작성 규칙(구조화·correlationId·마스킹·레벨)은 logging-observability를 따른다: 운영은 그렇게 남은 로그를 수집·검색·알람하는 파이프라인에 집중한다.

## 태그

`metrics` `SLO` `alert` `prometheus` `opentelemetry` `sentry` `dashboard` `tracing` `logger` `logging` `trace` `correlation_id` `structured_log` `observability` `devops` `ai-recommended`
