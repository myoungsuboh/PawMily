package com.petcare.sitter.dao;

import com.petcare.sitter.domain.Sitter;
import java.util.Optional;
import java.util.UUID;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 시터 등록/심사 쓰기 경로 (POST /registrations, PATCH /{id}/status).
 *
 * <p>skills/backEnd/RestController-spring-boot-rest.md 규칙 1: Controller → Service → DAO → Mapper(XML)
 * <p>SQL 은 resources/mapper/SitterRegistrationMapper.xml
 */
@Mapper
public interface SitterRegistrationDao {

    /** 409 판정용 — 이 사용자의 활성 시터 행이 이미 있는가. */
    boolean existsByUserId(@Param("userId") UUID userId);

    /** 시터 본문 INSERT (status=PENDING). */
    void insertSitter(Sitter sitter);

    /** availablePetTypes 자식 행 INSERT (3NF). */
    void insertPetTypes(@Param("sitterId") UUID sitterId, @Param("petTypes") java.util.List<String> petTypes);

    /** 심사 상태 변경. 영향받은 행 수 반환. */
    int updateStatus(
            @Param("sitterId") UUID sitterId,
            @Param("status") String status,
            @Param("updatedBy") UUID updatedBy);

    /** 상태 전이 검증·응답용 — 시터의 현재 상태만 조회. */
    Optional<Sitter> findStatusById(@Param("sitterId") UUID sitterId);
}
