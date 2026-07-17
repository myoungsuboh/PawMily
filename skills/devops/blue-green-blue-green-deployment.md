---
name: "무중단 배포: Blue-Green & Canary"
description: "Blue-Green·Canary·Rolling 배포 전략으로 다운타임 없이 새 버전을 릴리즈하고, 문제 발생 시 즉시 롤백하는 표준. 무중단 배포 방식을 고르거나 헬스체크·DB 마이그레이션·자동 롤백을 설계할 때 읽는다. 키워드: blue-green, canary, rolling, healthcheck, /health, /ready, rollback, zero-downtime."
---

# 무중단 배포: Blue-Green & Canary

**ID:** `SKL-BLUE-GREEN-DEPLOYMENT`  
**범위(Scope):** AI Recommended  
**우선순위:** High  
**적용 조건:** Blue-Green·Canary·Rolling 배포 전략으로 다운타임 없이 새 버전을 릴리즈하고, 문제 발생 시 즉시 롤백하는 표준. 무중단 배포 방식을 고르거나 헬스체크·DB 마이그레이션·자동 롤백을 설계할 때 읽는다. 키워드: blue-green, canary, rolling, healthcheck, /health, /ready, rollback, zero-downtime.

---

## 지시사항 (Instructions)

1. 헬스체크 엔드포인트(/health·/ready)를 구현하고 로드밸런서가 이를 기반으로 트래픽을 라우팅하게 한다.
2. 데이터베이스 스키마 변경은 애플리케이션 배포와 분리해 하위 호환(Expand-Contract) 방식으로 진행한다.
3. 배포 후 5~10분 관찰 기간을 두고 에러율·응답 시간이 기준치를 초과하면 자동 또는 즉시 수동 롤백한다.
4. 배포 이전 이미지·버전을 최소 2~3개 보존해 롤백이 즉시 가능하도록 유지한다.
5. 기능 플래그(Feature Flag)로 코드 배포와 기능 활성화를 분리해 위험을 낮춘다.

## 태그

`blue-green` `canary` `rolling` `healthcheck` `/health` `/ready` `rollback` `zero-downtime` `blue-green-deployment` `devops` `ai-recommended`
