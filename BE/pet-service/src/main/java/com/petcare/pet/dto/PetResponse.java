package com.petcare.pet.dto;

import com.petcare.pet.domain.Pet;
import com.petcare.pet.domain.PetGender;
import java.time.LocalDate;
import java.util.UUID;

/**
 * 펫 응답.
 *
 * <p>1_spack.md 응답 정의:
 * <ul>
 *   <li>POST /pets → 201: {@code {petId, name, species}}
 *   <li>PATCH /pets/{petId} → 200: {@code {petId, name}} (예시에는 personality 도 포함)
 * </ul>
 * 두 응답 모두 이 레코드로 표현한다 — 스펙이 명시한 필드를 모두 포함하며,
 * 마이 펫 화면(SCREEN-03)이 목록을 그리는 데 필요한 필드도 함께 준다.
 *
 * <p>skills/backEnd/MVC-architecture-layering.md 규칙 4:
 * "DB 엔티티를 컨트롤러/뷰까지 그대로 노출하지 않는다" — 감사 컬럼 등 내부 필드는 제외.
 */
public record PetResponse(
        UUID petId,
        String name,
        String species,
        String breed,
        LocalDate birthDate,
        PetGender gender,
        Boolean neutered,
        String personality,
        String walkHabits,
        String notes,
        String medicalHistory,
        String profileImageUrl) {

    public static PetResponse from(Pet pet) {
        return new PetResponse(
                pet.getId(),
                pet.getName(),
                pet.getSpecies(),
                pet.getBreed(),
                pet.getBirthDate(),
                pet.getGender(),
                pet.getNeutered(),
                pet.getPersonality(),
                pet.getWalkHabits(),
                pet.getNotes(),
                pet.getMedicalHistory(),
                pet.getProfileImageUrl());
    }
}
