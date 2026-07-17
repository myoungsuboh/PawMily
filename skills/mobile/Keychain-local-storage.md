---
name: "모바일 로컬 저장소 선택 가이드"
description: "iOS·Android의 저장소 옵션(설정값·보안 토큰·관계형 데이터·파일)을 용도별로 매칭하고 잘못 쓰면 생기는 함정을 정리한 가이드. 로컬에 무엇을 어디에 저장할지 고를 때, 토큰·캐시·DB 저장 위치를 정할 때 읽는다. 키워드: Keychain, SharedPreferences, UserDefaults, EncryptedSharedPreferences, DataStore, FileManager, SwiftData, Room."
---

# 모바일 로컬 저장소 선택 가이드

**ID:** `SKL-LOCAL-STORAGE`  
**범위(Scope):** AI Recommended  
**우선순위:** High  
**적용 조건:** iOS·Android의 저장소 옵션(설정값·보안 토큰·관계형 데이터·파일)을 용도별로 매칭하고 잘못 쓰면 생기는 함정을 정리한 가이드. 로컬에 무엇을 어디에 저장할지 고를 때, 토큰·캐시·DB 저장 위치를 정할 때 읽는다. 키워드: Keychain, SharedPreferences, UserDefaults, EncryptedSharedPreferences, DataStore, FileManager, SwiftData, Room.

---

## 지시사항 (Instructions)

1. 저장 용도(설정값·토큰·관계형·파일)별로 저장소를 분리해 선택한다.
2. 인증 토큰은 iOS Keychain·Android EncryptedSharedPreferences 보안 저장소에 둔다.
3. 설정값은 iOS UserDefaults(@AppStorage)·Android DataStore 에 저장한다.
4. 대량 관계형 데이터는 SQLite 기반 저장소(SwiftData/Core Data, Room)를 쓴다.
5. 민감 데이터를 평문 SharedPreferences/UserDefaults/파일에 저장하지 않는다.

## 태그

`Keychain` `SharedPreferences` `UserDefaults` `EncryptedSharedPreferences` `DataStore` `FileManager` `SwiftData` `Room` `local-storage` `mobile` `ai-recommended`
