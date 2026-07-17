---
name: "실시간 통신 클라이언트 (WebSocket / SSE)"
description: "WebSocket(양방향)·SSE(서버→클라 단방향) 클라이언트 구현 표준. 알림·피드·채팅 같은 실시간 기능을 붙일 때, 재연결·연결 상태·정리를 다룰 때 읽는다. 키워드: WebSocket, SSE, EventSource, reconnect, exponential backoff, realtime, pubsub."
---

# 실시간 통신 클라이언트 (WebSocket / SSE)

**ID:** `SKL-REALTIME-CLIENT`  
**범위(Scope):** AI Recommended  
**우선순위:** High  
**적용 조건:** WebSocket(양방향)·SSE(서버→클라 단방향) 클라이언트 구현 표준. 알림·피드·채팅 같은 실시간 기능을 붙일 때, 재연결·연결 상태·정리를 다룰 때 읽는다. 키워드: WebSocket, SSE, EventSource, reconnect, exponential backoff, realtime, pubsub.

---

## 지시사항 (Instructions)

1. 단방향 서버 푸시(알림·피드)는 SSE, 양방향 대화(채팅·협업)는 WebSocket을 쓴다.
2. 연결 끊김 시 지수 백오프(1s→2s→4s…최대 30s)로 자동 재연결하고 최대 재시도를 둔다.
3. 언마운트 시 반드시 연결을 닫아(close()) 메모리 누수를 막는다.
4. 연결 상태(connecting·open·closed·error)를 상태 관리에 노출해 UI에 표시한다.
5. 메시지 타입별 핸들러를 명시 등록하고, 예상 못한 메시지는 로그 후 무시한다.

## 태그

`WebSocket` `SSE` `EventSource` `reconnect` `exponential backoff` `realtime` `pubsub` `websocket` `sse` `ws` `realtime-client` `frontEnd` `ai-recommended`
