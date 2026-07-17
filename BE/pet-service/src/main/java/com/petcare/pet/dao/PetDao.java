package com.petcare.pet.dao;

import com.petcare.pet.domain.Pet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * Pet 데이터 접근.
 *
 * <p>skills/backEnd/RestController-spring-boot-rest.md 규칙 1: Controller → Service → DAO → Mapper(XML)
 * <p>SQL 은 resources/mapper/PetMapper.xml (규칙 4)
 * <p>모든 조회에 {@code deleted_at IS NULL} 포함 (soft-delete-audit 규칙 4)
 */
@Mapper
public interface PetDao {

    void insert(Pet pet);

    Optional<Pet> findById(@Param("id") UUID id);

    /** 보호자의 펫 목록 (마이 펫 화면). */
    List<Pet> findByOwnerId(@Param("ownerId") UUID ownerId);

    /**
     * POL-07 중복 검사 — 같은 보호자에 이름+종이 완전히 일치하는 활성 펫이 있는가.
     *
     * <p>DB 부분 유니크 인덱스가 최종 방어선이지만, 사전 조회로 409 를 명확히 돌려준다.
     * (경합 시에는 DuplicateKeyException 으로 잡힌다 — 서비스 레이어 참조)
     *
     * @param excludeId 수정 시 자기 자신은 제외 (없으면 null)
     */
    boolean existsByOwnerAndNameAndSpecies(
            @Param("ownerId") UUID ownerId,
            @Param("name") String name,
            @Param("species") String species,
            @Param("excludeId") UUID excludeId);

    /** 부분 수정 (PATCH) — null 이 아닌 필드만 갱신한다. 영향받은 행 수를 반환. */
    int update(Pet pet);
}
