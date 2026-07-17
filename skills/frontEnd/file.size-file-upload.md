---
name: "파일 업로드 및 유효성 검사 (File Upload & Validation)"
description: "안전하고 사용자 친화적인 파일 업로드 환경을 구축하기 위한 표준입니다. 파일 선택·검증·다중 업로드 UI를 구현할 때 읽습니다. 키워드: file.size, 확장자 제한, allowedTypes, 업로드 Queue, Progress."
---

# 파일 업로드 및 유효성 검사 (File Upload & Validation)

**ID:** `SKL-FILE-UPLOAD`  
**범위(Scope):** AI Recommended  
**우선순위:** High  
**적용 조건:** 안전하고 사용자 친화적인 파일 업로드 환경을 구축하기 위한 표준입니다. 파일 선택·검증·다중 업로드 UI를 구현할 때 읽습니다. 키워드: file.size, 확장자 제한, allowedTypes, 업로드 Queue, Progress.

---

## 지시사항 (Instructions)

1. 업로드 전 클라이언트에서 용량과 확장자를 먼저 검증한다.
2. 파일 선택 직후 즉시 유효성 결과를 피드백한다.
3. 다중 업로드는 Queue·Progress·Status를 UI로 명확히 노출한다.

## 태그

`file.size` `확장자 제한` `allowedTypes` `업로드 Queue` `Progress` `FileReader` `FormData` `multipart` `input type=\'file\'` `accept=` `createObjectURL` `drag-and-drop` `file-upload` `frontEnd` `ai-recommended`
