---
name: "모바일 비동기/에러 처리 표준"
description: "Swift Concurrency(async/await, Task)와 Kotlin Coroutine을 같은 멘탈 모델로 다루는 가이드. 화면 라이프사이클에 묶인 작업 취소·병렬/순차 실행·에러 분류·재시도·사용자 메시지 변환을 정할 때 읽는다. 키워드: coroutine, suspend, async/await, Task, Result.failure, try-catch, Throwable, Dispatchers, CoroutineExceptionHandler."
---

# 모바일 비동기/에러 처리 표준

**ID:** `SKL-ASYNC-ERROR-HANDLING`  
**범위(Scope):** AI Recommended  
**우선순위:** High  
**적용 조건:** Swift Concurrency(async/await, Task)와 Kotlin Coroutine을 같은 멘탈 모델로 다루는 가이드. 화면 라이프사이클에 묶인 작업 취소·병렬/순차 실행·에러 분류·재시도·사용자 메시지 변환을 정할 때 읽는다. 키워드: coroutine, suspend, async/await, Task, Result.failure, try-catch, Throwable, Dispatchers, CoroutineExceptionHandler.

---

## 지시사항 (Instructions)

1. 비동기 작업은 화면 라이프사이클 스코프에 묶어 이탈 시 취소한다.
2. 독립 작업은 병렬(async let·awaitAll)로, 의존 작업은 순차로 실행한다.
3. UI 갱신(state 수정)은 메인 스레드에서 수행하고, 무거운 작업은 백그라운드로 보낸다.
4. 에러는 네트워크·인증·서버 등 유형별로 분류해 사용자 메시지로 변환한다.
5. 일시 오류는 지수 백오프로 재시도하되, 변경 요청(POST/PUT/DELETE)은 자동 재시도하지 않는다.

## 태그

`coroutine` `suspend` `async/await` `Task` `Result.failure` `try-catch` `Throwable` `Dispatchers` `CoroutineExceptionHandler` `async-error-handling` `mobile` `ai-recommended`
