---
name: "이메일 & 알림 발송"
description: "이메일·SMS·푸시·인앱 알림 발송의 채널 추상화, 비동기 큐 발송, 템플릿 관리, 발송 이력·추적 표준. 스택에 무관한 범용 알림 발송 표준으로, 알림 발송 기능을 설계·구현하거나 채널·벤더를 추가/교체할 때, opt-out 동의·트랜잭션/마케팅 분리·전송성(SPF/DKIM)을 정할 때 읽는다. 키워드: email, notification, smtp, sendgrid, ses, sms, push, template, opt-out, queue, SPF, DKIM, DMARC."
---

# 이메일 & 알림 발송

**ID:** `SKL-EMAIL-NOTIFICATION`  
**범위(Scope):** AI Recommended  
**우선순위:** High  
**적용 조건:** 이메일·SMS·푸시·인앱 알림 발송의 채널 추상화, 비동기 큐 발송, 템플릿 관리, 발송 이력·추적 표준. 스택에 무관한 범용 알림 발송 표준으로, 알림 발송 기능을 설계·구현하거나 채널·벤더를 추가/교체할 때, opt-out 동의·트랜잭션/마케팅 분리·전송성(SPF/DKIM)을 정할 때 읽는다. 키워드: email, notification, smtp, sendgrid, ses, sms, push, template, opt-out, queue, SPF, DKIM, DMARC.

---

## 지시사항 (Instructions)

1. 채널 추상화: 알림 채널(이메일·SMS·앱 푸시)을 공통 인터페이스로 추상화해, 채널별 벤더 변경이 서비스 로직에 영향을 주지 않게 한다.
2. 비동기 큐 발송: 이메일·SMS·푸시 발송은 동기 HTTP 경로에서 직접 호출하지 않고 큐(비동기 잡)를 통해 처리한다: 외부 발송 지연/실패가 요청 응답을 막지 않도록 한다.
3. 발송 이력 기록: 발송 이력(수신자·채널·템플릿·상태·타임스탬프)을 DB에 기록해 재발송과 감사 추적을 지원한다.
4. opt-out 동의 존중: 사용자별 알림 수신 설정(opt-out)을 존중하고, 발송 전에 수신 동의 여부를 확인한다.
5. 트랜잭션/마케팅 분리: 트랜잭션 이메일(회원가입·비밀번호 재설정)과 마케팅 이메일을 별도 발신 도메인·IP로 분리한다.
6. 전송성 확보: SPF·DKIM·DMARC 인증을 갖춰 발신 도메인의 신뢰도와 도달률을 유지한다.

## 태그

`email` `notification` `smtp` `sendgrid` `ses` `sms` `push` `template` `opt-out` `queue` `SPF` `DKIM` `DMARC` `email-notification` `backEnd` `ai-recommended`
