package com.petcare.pet.domain;

/**
 * 펫 성별.
 *
 * <p>1_spack.md ENT-10 Pet.gender — {@code enum: MALE|FEMALE|UNKNOWN}
 * <p>DB CHECK 제약 ck_pets_gender 와 동일. 기본 EnumTypeHandler 로 name() 이 그대로 저장된다.
 */
public enum PetGender {
    MALE,
    FEMALE,
    UNKNOWN
}
