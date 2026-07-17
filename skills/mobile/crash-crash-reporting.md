---
name: "크래시 리포팅 & 모니터링 (Crash Reporting)"
description: "모바일 크래시 수집·심볼리케이션·ANR 추적·안정성 지표 모니터링 표준. 크래시 리포팅 SDK를 통합하거나 릴리스 안정성 기준·알림을 정할 때 읽는다. 키워드: crash, Crashlytics, Sentry, ANR, symbolication, dSYM, breadcrumb, stability, crash-free."
---

# 크래시 리포팅 & 모니터링 (Crash Reporting)

**ID:** `SKL-CRASH-REPORTING`  
**범위(Scope):** AI Recommended  
**우선순위:** High  
**적용 조건:** 모바일 크래시 수집·심볼리케이션·ANR 추적·안정성 지표 모니터링 표준. 크래시 리포팅 SDK를 통합하거나 릴리스 안정성 기준·알림을 정할 때 읽는다. 키워드: crash, Crashlytics, Sentry, ANR, symbolication, dSYM, breadcrumb, stability, crash-free.

---

## 지시사항 (Instructions)

1. Crashlytics·Sentry 등 크래시 리포팅 SDK를 통합하고, 릴리스마다 dSYM·mapping 파일을 업로드해 심볼리케이션을 보장한다.
2. 크래시 프리 사용자 비율(Crash-free users) 을 핵심 안정성 지표로 모니터링하고 릴리스 기준(예: 99.5%)을 설정한다.
3. Android ANR(Application Not Responding)과 iOS Hang을 별도 추적해 UI 스레드 블로킹을 감지한다.
4. 크래시에 사용자 컨텍스트(화면·액션 breadcrumb·기기 정보)를 첨부하되 PII는 마스킹한다.
5. 치명적 크래시는 알림(Slack·PagerDuty)을 설정하고, 신규 릴리스의 크래시 급증을 자동 감지한다.

## 태그

`crash` `Crashlytics` `Sentry` `ANR` `symbolication` `dSYM` `breadcrumb` `stability` `crash-free` `crashlytics` `sentry` `anr` `dsym` `crash-reporting` `mobile` `ai-recommended`
