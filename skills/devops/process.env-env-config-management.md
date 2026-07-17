---
name: "환경 설정 & 구성 관리"
description: "개발·스테이징·프로덕션 환경별 설정을 분리하고 12-Factor App 원칙으로 설정을 외부화하는 표준. 환경 변수·.env 파일·Config 객체·Feature Flag 를 정하거나 설정 누락 검증을 다룰 때 읽는다. 키워드: process.env, os.environ, dotenv, .env, config, feature_flag, 12-factor."
---

# 환경 설정 & 구성 관리

**ID:** `SKL-ENV-CONFIG-MANAGEMENT`  
**범위(Scope):** AI Recommended  
**우선순위:** High  
**적용 조건:** 개발·스테이징·프로덕션 환경별 설정을 분리하고 12-Factor App 원칙으로 설정을 외부화하는 표준. 환경 변수·.env 파일·Config 객체·Feature Flag 를 정하거나 설정 누락 검증을 다룰 때 읽는다. 키워드: process.env, os.environ, dotenv, .env, config, feature_flag, 12-factor.

---

## 지시사항 (Instructions)

1. 코드와 설정을 분리한다: 환경에 따라 달라지는 모든 값은 환경 변수로 외부화한다 (12-Factor App).
2. 환경별 설정 파일(.env.development·.env.staging·.env.production)을 분리하고, .env.production은 코드 저장소에 포함하지 않는다.
3. 시작 시 필수 환경 변수가 모두 존재하는지 검증하고, 누락 시 명확한 오류 메시지와 함께 즉시 종료한다.
4. 설정값은 단일 Config 객체로 중앙화해 직접 process.env / os.environ 접근을 코드 전반에 분산시키지 않는다.
5. Feature Flag는 코드 배포 없이 기능을 켜고 끌 수 있도록 환경 변수 또는 원격 설정 서비스로 관리한다.

## 태그

`process.env` `os.environ` `dotenv` `.env` `config` `feature_flag` `12-factor` `env-config-management` `devops` `ai-recommended`
