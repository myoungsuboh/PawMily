package com.petcare.sitter.domain;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Sitter 애그리거트 루트 (ENT-17 / AGG-10).
 *
 * <p>도메인 규칙 (2_ddd.md AGG-10):
 * <ul>
 *   <li>{@code userId is unique} — 부분 유니크 인덱스 ux_sitters_user (활성 레코드 한정)
 *   <li>{@code status in {PENDING, APPROVED, REJECTED}} — {@link SitterStatus} + DB CHECK
 * </ul>
 *
 * <p>배열 속성(availablePetTypes/availableDates/careTypesOffered)은 3NF 자식 테이블로 분해되어 있고
 * (db_schema.json), 여기서는 조회 결과를 담는 컬렉션으로 채운다.
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Sitter {

    private UUID id;
    private UUID userId;
    private String name;
    private String profileImageUrl;
    private String experience;
    private String careStyle;
    private String location;
    private SitterStatus status;

    // 자식 테이블에서 채워지는 컬렉션 (3NF 분해 — sitter_available_pet_types 등)
    @Builder.Default
    private List<String> availablePetTypes = new ArrayList<>();
    @Builder.Default
    private List<LocalDate> availableDates = new ArrayList<>();
    @Builder.Default
    private List<String> careTypesOffered = new ArrayList<>();

    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
    private OffsetDateTime deletedAt;
    private UUID createdBy;
    private UUID updatedBy;
    private UUID deletedBy;
}
