package com.petcare.userauth.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import java.util.Arrays;

/**
 * 사용자 역할.
 *
 * <p>1_spack.md ENT-18 User.role — {@code enum: pet_owner|pet_sitter|admin}
 * <p>전송 값이 <b>소문자</b>임에 유의. 2_ddd.md AGG-09 는 대문자로 적고 있으나,
 * enum 값은 FE↔BE 가 실제로 주고받는 wire value 이므로 API 계약 문서인 1_spack.md 를 따른다
 * (_workspace/spec-conflicts.md 충돌 D).
 */
public enum UserRole {
    PET_OWNER("pet_owner"),
    PET_SITTER("pet_sitter"),
    ADMIN("admin");

    private final String value;

    UserRole(String value) {
        this.value = value;
    }

    /** JSON 직렬화 및 DB 저장에 쓰이는 값. */
    @JsonValue
    public String value() {
        return value;
    }

    @JsonCreator
    public static UserRole from(String raw) {
        return Arrays.stream(values())
                .filter(r -> r.value.equals(raw))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("unknown role: " + raw));
    }
}
