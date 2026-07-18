package com.petcare.sitter.domain.search;

import java.util.List;

/**
 * 검색용 동물 종류 (GET /sitters 의 petType 파라미터).
 *
 * <p>1_spack.md: {@code enum: DOG|CAT|ETC}
 *
 * <p><b>충돌 K</b>: 검색은 enum 이지만 저장 데이터({@code sitter_available_pet_types.pet_type})는
 * 자유 문자열(예 "강아지","고양이")이다. 각 enum 이 매치할 문자열 집합을 여기서 정의한다.
 * 매퍼는 이 집합과 {@code LOWER(pet_type)} 를 대조한다 (대소문자 무시).
 * → _workspace/spec-conflicts.md 충돌 K
 */
public enum PetTypeFilter {
    DOG(List.of("dog", "강아지", "개")),
    CAT(List.of("cat", "고양이", "냥이")),
    ETC(List.of("etc", "기타", "그 외", "그외"));

    private final List<String> acceptedValues;

    PetTypeFilter(List<String> acceptedValues) {
        this.acceptedValues = acceptedValues;
    }

    /** 이 종류로 인정하는 저장 문자열 집합 (소문자). 매퍼가 LOWER(pet_type) 와 대조. */
    public List<String> acceptedValues() {
        return acceptedValues;
    }
}
