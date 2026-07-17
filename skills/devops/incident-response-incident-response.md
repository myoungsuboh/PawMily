---
name: "장애 대응 & 포스트모템 (Incident Response)"
description: "운영 장애를 탐지·완화·복구하고 비난 없는 회고로 재발을 막는 스택 중립 가이드. 심각도(SEV) 등급, 역할 분리(지휘·소통·작업), 완화 우선, 실시간 타임라인, 블레임리스 포스트모템, 액션 아이템·런북 추적을 다룬다. 운영 장애가 터졌을 때, 온콜 체계를 세울 때, 사고 후 회고를 작성할 때 읽는다. 키워드: incident-response, postmortem, severity, on-call, runbook, blameless, RCA, mitigation, MTTR."
---

# 장애 대응 & 포스트모템 (Incident Response)

**ID:** `SKL-INCIDENT-RESPONSE`  
**범위(Scope):** AI Recommended  
**우선순위:** High  
**적용 조건:** 운영 장애를 탐지·완화·복구하고 비난 없는 회고로 재발을 막는 스택 중립 가이드. 심각도(SEV) 등급, 역할 분리(지휘·소통·작업), 완화 우선, 실시간 타임라인, 블레임리스 포스트모템, 액션 아이템·런북 추적을 다룬다. 운영 장애가 터졌을 때, 온콜 체계를 세울 때, 사고 후 회고를 작성할 때 읽는다. 키워드: incident-response, postmortem, severity, on-call, runbook, blameless, RCA, mitigation, MTTR.

---

## 지시사항 (Instructions)

1. 심각도(SEV)로 대응 규모를 정한다: 모든 장애를 같은 강도로 다루지 않는다. 등급이 에스컬레이션·알림·소집 범위를 결정한다.
2. 역할을 분리한다: 지휘(Incident Commander)·소통(Comms)·작업(Ops)·기록(Scribe)을 나눈다. 한 명이 고치면서 보고·기록까지 하면 둘 다 늦는다. 특히 타임라인 기록은 IC가 겸하지 말고 Scribe에게 맡긴다(지휘 집중).
3. 완화가 근본원인보다 먼저: 먼저 서비스를 회복시킨다(롤백·페일오버·기능 끄기). 원인 분석(RCA)은 불 끄고 나서.
4. 타임라인을 실시간 기록한다: 발생·탐지·완화·해결 시각과 한 행동을 남긴다. 기억은 못 믿는다.
5. 포스트모템은 비난 없이: 사람의 실수가 아니라 그것을 허용한 시스템·프로세스를 고친다. 처벌하면 다음엔 숨긴다.
6. 교훈을 추적 가능한 액션으로: 회고의 개선책을 담당·기한 있는 티켓으로. 반복되는 대응은 런북으로 문서화한다.

## 태그

`incident-response` `postmortem` `severity` `on-call` `runbook` `blameless` `RCA` `mitigation` `MTTR` `devops` `ai-recommended`
