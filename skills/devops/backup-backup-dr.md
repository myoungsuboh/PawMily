---
name: "백업 & 재해 복구 (DR)"
description: "데이터 백업 전략(3-2-1 규칙), RTO/RPO 목표 설정, 재해 복구 절차와 백업 검증 자동화로 비즈니스 연속성을 보장하는 표준. 백업 정책을 설계하거나 DR 절차·복원 테스트를 정할 때 읽는다. 키워드: backup, restore, RTO, RPO, disaster-recovery, replication, snapshot."
---

# 백업 & 재해 복구 (DR)

**ID:** `SKL-BACKUP-DR`  
**범위(Scope):** AI Recommended  
**우선순위:** High  
**적용 조건:** 데이터 백업 전략(3-2-1 규칙), RTO/RPO 목표 설정, 재해 복구 절차와 백업 검증 자동화로 비즈니스 연속성을 보장하는 표준. 백업 정책을 설계하거나 DR 절차·복원 테스트를 정할 때 읽는다. 키워드: backup, restore, RTO, RPO, disaster-recovery, replication, snapshot.

---

## 지시사항 (Instructions)

1. 백업은 3-2-1 규칙을 따른다: 데이터 복사본 3개, 2가지 다른 미디어, 1개는 오프사이트(다른 리전/클라우드).
2. RTO(복구 목표 시간)와 RPO(복구 지점 목표)를 비즈니스 요구사항으로 명시하고 인프라 설계에 반영한다.
3. DB 백업은 전체 백업(주 1회) + 증분 백업(일 1회) + WAL/Binlog 연속 백업으로 RPO를 최소화한다.
4. 백업 파일은 암호화해 저장하고, 복호화 키는 백업과 별도 위치에 관리한다.
5. 백업 복원 테스트를 분기별 이상 정기적으로 수행하고 실제 복원 시간을 RTO 목표와 비교 검증한다.

## 태그

`backup` `restore` `RTO` `RPO` `disaster-recovery` `replication` `snapshot` `backup-dr` `devops` `ai-recommended`
