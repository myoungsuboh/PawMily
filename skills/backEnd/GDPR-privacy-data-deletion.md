---
name: "개인정보 삭제 & 잊혀질 권리 (Privacy Data Deletion)"
description: "사용자가 계정/데이터 삭제를 요청했을 때 soft delete·hard delete·cascade·감사 로그 익명화·위치/이메일 마스킹을 일관되게 처리하는 표준. GDPR Art.17·개인정보보호법 제36조·PIPL 대응이나 탈퇴/삭제 플로우를 설계할 때 읽는다. 키워드: GDPR, anonymize, personalData, softDelete, hardDelete, 잊혀질 권리, 데이터 이동권."
---

# 개인정보 삭제 & 잊혀질 권리 (Privacy Data Deletion)

**ID:** `SKL-PRIVACY-DATA-DELETION`  
**범위(Scope):** AI Recommended  
**우선순위:** High  
**적용 조건:** 사용자가 계정/데이터 삭제를 요청했을 때 soft delete·hard delete·cascade·감사 로그 익명화·위치/이메일 마스킹을 일관되게 처리하는 표준. GDPR Art.17·개인정보보호법 제36조·PIPL 대응이나 탈퇴/삭제 플로우를 설계할 때 읽는다. 키워드: GDPR, anonymize, personalData, softDelete, hardDelete, 잊혀질 권리, 데이터 이동권.

---

## 지시사항 (Instructions)

1. 삭제 요청은 soft delete(상태 변경)와 hard delete(영구 삭제)를 분류해 처리한다.
2. 대량 삭제는 비동기 Saga 잡으로 단계별로 실행한다(일부 실패 시 재시도 가능).
3. 감사 로그는 삭제 대신 식별자를 익명화(가명화)해 보존한다.
4. 위치 좌표는 마스킹하고 이메일은 해시/가명으로 치환한다.
5. 삭제 요청 후 30일 유예 기간을 두고 복구 가능하게 한다.
6. 분산된 모든 곳(DB·외부 스토리지·분석 도구)에서 삭제해야 진정한 잊혀질 권리다.

## 태그

`GDPR` `anonymize` `personalData` `softDelete` `hardDelete` `잊혀질 권리` `데이터 이동권` `privacy-data-deletion` `backEnd` `ai-recommended`
