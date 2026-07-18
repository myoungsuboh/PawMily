package com.petcare.sitter.dao;

import com.petcare.sitter.domain.Review;
import com.petcare.sitter.domain.Sitter;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 시터 프로필 조회 (GET /sitters/{sitterId}).
 *
 * <p>자식 테이블(3NF 분해)과 후기를 각각 조회해 서비스가 조립한다.
 * 단일 프로필 조회라 소수의 인덱스 조회로 충분하다 (성능 민감 경로 아님 — 검색과 달리).
 *
 * <p>모든 조회에 {@code deleted_at IS NULL} (soft-delete-audit 규칙 4).
 */
@Mapper
public interface SitterProfileDao {

    Optional<Sitter> findById(@Param("id") UUID id);

    List<String> findPetTypes(@Param("sitterId") UUID sitterId);

    List<LocalDate> findAvailableDates(@Param("sitterId") UUID sitterId);

    List<String> findCareTypesOffered(@Param("sitterId") UUID sitterId);

    List<Review> findReviews(@Param("sitterId") UUID sitterId);
}
