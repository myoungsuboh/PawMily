package com.petcare.userauth.dao;

import com.petcare.userauth.domain.SocialProvider;
import com.petcare.userauth.domain.User;
import java.util.Optional;
import java.util.UUID;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * User 데이터 접근.
 *
 * <p>skills/backEnd/RestController-spring-boot-rest.md 규칙 1: Controller → Service → DAO → Mapper(XML)
 * <p>실제 SQL 은 resources/mapper/UserMapper.xml 에 있다 (규칙 4).
 *
 * <p>모든 조회는 {@code deleted_at IS NULL} 을 포함한다
 * (skills/db/soft-delete-soft-delete-audit.md 규칙 4: 활성 레코드 기본 필터).
 */
@Mapper
public interface UserDao {

    /** 소셜 계정으로 기존 사용자 조회 (활성 레코드 한정). */
    Optional<User> findBySocialAccount(
            @Param("socialProvider") SocialProvider socialProvider, @Param("socialId") String socialId);

    Optional<User> findById(@Param("id") UUID id);

    Optional<User> findByEmail(@Param("email") String email);

    void insert(User user);

    /** 역할 변경 (PUT /users/{userId}/role). 영향받은 행 수를 반환한다. */
    int updateRole(@Param("id") UUID id, @Param("role") String role, @Param("updatedBy") UUID updatedBy);
}
