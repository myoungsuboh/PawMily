---
name: "프로젝트 아키텍처 (Project Architecture)"
description: "프로젝트의 디렉토리 구조 및 핵심 라이브러리 활용 가이드라인을 정의한다. 새 파일/모듈을 어디에 둘지, 일관된 구조를 유지할지 판단할 때 읽는다. 키워드 디렉토리 구조, @core, @layouts, api 모듈, utils."
---

# 프로젝트 아키텍처 (Project Architecture)

**ID:** `SKL-PROJECT-ARCHITECTURE`  
**범위(Scope):** AI Recommended  
**우선순위:** High  
**적용 조건:** 프로젝트의 디렉토리 구조 및 핵심 라이브러리 활용 가이드라인을 정의한다. 새 파일/모듈을 어디에 둘지, 일관된 구조를 유지할지 판단할 때 읽는다. 키워드 디렉토리 구조, @core, @layouts, api 모듈, utils.

---

## 지시사항 (Instructions)

1. @core는 수정보다 상속/확장하여 사용한다.
2. 레이아웃, API, 플러그인, 유틸리티는 각각 정해진 디렉토리에서만 관리한다.
3. 모든 API 호출 함수는 Api 접미사로 export한다.
4. 컴포넌트는 재사용 단위(src/components)와 페이지 단위(src/views)로 구분한다.

## 태그

`src/components` `src/pages` `src/composables` `src/store` `src/utils` `project-architecture` `frontEnd` `ai-recommended`
