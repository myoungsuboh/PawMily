package com.petcare.sitter.dto;

import java.util.List;
import java.util.UUID;

/**
 * 시터 검색 결과 항목 (GET /sitters 응답의 item: SitterSummary).
 *
 * <p>1_spack.md 예시: {@code {"sitterId","name","rating":4.9,"careTypesOffered":[...]}}
 *
 * @param sitterId         시터 식별자
 * @param name             시터 이름
 * @param rating           평균 평점 (후기 없으면 null)
 * @param careTypesOffered 이수한 돌봄 유형 뱃지
 */
public record SitterSummary(
        UUID sitterId,
        String name,
        Double rating,
        List<String> careTypesOffered) {}
