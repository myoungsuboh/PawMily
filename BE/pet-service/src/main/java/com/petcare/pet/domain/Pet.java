package com.petcare.pet.domain;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Pet 애그리거트 루트 (ENT-10 / AGG-08).
 *
 * <p>도메인 규칙 (2_ddd.md AGG-08):
 * <ul>
 *   <li>{@code name is not empty} — DB CHECK ck_pets_name_not_empty + Bean Validation
 *   <li>{@code species is not empty} — DB CHECK ck_pets_species_not_empty + Bean Validation
 *   <li>{@code birthDate is not null} — NOT NULL
 *   <li>{@code name, species, userId combination is unique} — 부분 유니크 인덱스
 *       ux_pets_owner_name_species (활성 레코드 한정) → POL-07 중복 등록 방지
 * </ul>
 *
 * <p>테이블 pets. 감사/논리삭제 컬럼은 skills/db/soft-delete-soft-delete-audit.md 규칙 2.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Pet {

    private UUID id;
    private UUID ownerId;
    private String name;
    private String species;
    private String breed;
    private LocalDate birthDate;
    private PetGender gender;
    private Boolean neutered;
    private String personality;
    private String walkHabits;
    private String notes;
    private String medicalHistory;
    private String profileImageUrl;

    // 감사 컬럼 (soft-delete-audit 규칙 2)
    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
    private OffsetDateTime deletedAt;
    private UUID createdBy;
    private UUID updatedBy;
    private UUID deletedBy;

    /**
     * 이 펫이 해당 사용자의 소유인가.
     *
     * <p>1_spack.md PATCH /pets/{petId} 소유권 검사: {@code Pet.ownerId == requester.userId}
     */
    public boolean isOwnedBy(UUID userId) {
        return ownerId != null && ownerId.equals(userId);
    }
}
