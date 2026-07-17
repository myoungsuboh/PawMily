---
name: "WebSocket 실시간 통신 (STOMP + Redis Pub/Sub)"
description: "Spring WebSocket과 STOMP로 라이브 위치 공유·채팅·실시간 알림·협업 도구 등 양방향 실시간 통신을 다중 인스턴스 환경에서 구현하는 표준. 실시간 양방향 기능을 만들거나 다중 인스턴스 메시지 브리지·인증·백프레셔를 설계할 때 읽는다. 키워드: websocket, STOMP, SimpMessagingTemplate, @MessageMapping, @SendTo, spring-websocket, Redis Pub/Sub."
---

# WebSocket 실시간 통신 (STOMP + Redis Pub/Sub)

**ID:** `SKL-WEBSOCKET-REALTIME`  
**범위(Scope):** AI Recommended  
**우선순위:** High  
**적용 조건:** Spring WebSocket과 STOMP로 라이브 위치 공유·채팅·실시간 알림·협업 도구 등 양방향 실시간 통신을 다중 인스턴스 환경에서 구현하는 표준. 실시간 양방향 기능을 만들거나 다중 인스턴스 메시지 브리지·인증·백프레셔를 설계할 때 읽는다. 키워드: websocket, STOMP, SimpMessagingTemplate, @MessageMapping, @SendTo, spring-websocket, Redis Pub/Sub.

---

## 지시사항 (Instructions)

1. 양방향 통신은 Spring WebSocket 과 STOMP 프로토콜로 구현한다 (사내 표준 조합).
2. 핸드셰이크 시점에 JWT 로 사용자를 인증한다.
3. 다중 인스턴스에서는 Redis Pub/Sub 으로 메시지를 브리지한다.
4. 1:1 메시지는 사용자 전용 destination(/user/queue)으로 발행한다.
5. 고빈도 위치 전송은 백프레셔와 옵트인으로 제어한다.

## 태그

`websocket` `STOMP` `SimpMessagingTemplate` `@MessageMapping` `@SendTo` `spring-websocket` `Redis Pub/Sub` `websocket-realtime` `backEnd` `ai-recommended`
