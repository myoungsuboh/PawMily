package com.petcare.userauth.dao;

import com.petcare.userauth.domain.AuthToken;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * AuthToken 데이터 접근 — 리프레시 토큰 회전/재사용 탐지/패밀리 무효화.
 *
 * <p>skills/security/jwt-jwt-refresh-rotation.md 규칙 1~4
 * <p>SQL 은 resources/mapper/AuthTokenMapper.xml
 */
@Mapper
public interface AuthTokenDao {

    void insert(AuthToken token);

    /**
     * 해시로 토큰 조회.
     *
     * <p>재사용 탐지(규칙 2)를 위해 <b>이미 소비/폐기된 행도 함께</b> 조회해야 하므로
     * usedAt/revokedAt 조건을 걸지 않는다. 유효성 판단은 {@link AuthToken#isUsable} 이 한다.
     */
    Optional<AuthToken> findByRefreshTokenHash(@Param("hash") String hash);

    /** 회전: 이 토큰을 소비 처리 (규칙 1 — 1회용). 낙관적 동시성 제어를 위해 조건부 갱신. */
    int markUsed(@Param("id") UUID id, @Param("now") OffsetDateTime now);

    /** 패밀리 전체 폐기 (규칙 3 — 재사용 탐지 시 / 규칙 7 — 로그아웃 시). */
    int revokeFamily(
            @Param("familyId") UUID familyId,
            @Param("reason") String reason,
            @Param("now") OffsetDateTime now);

    /** 사용자의 모든 토큰 폐기 (규칙 7 — 로그아웃·보안 이벤트). */
    int revokeAllForUser(
            @Param("userId") UUID userId,
            @Param("reason") String reason,
            @Param("now") OffsetDateTime now);

    /** 패밀리 내 유효 토큰 수 — 테스트/검증용. */
    int countUsableInFamily(@Param("familyId") UUID familyId, @Param("now") OffsetDateTime now);
}
