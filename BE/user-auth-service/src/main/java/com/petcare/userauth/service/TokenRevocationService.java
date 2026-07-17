package com.petcare.userauth.service;

import com.petcare.userauth.dao.AuthTokenDao;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 토큰 폐기 — <b>독립 트랜잭션</b>으로 수행한다.
 *
 * <p><b>왜 REQUIRES_NEW 인가</b>: 재사용 탐지 시 우리는 (1) 패밀리를 무효화하고 (2) 요청을 401 로 거절한다.
 * 그런데 거절을 위해 예외를 던지면 호출한 트랜잭션이 롤백되고, 같은 트랜잭션 안에서 한 무효화까지
 * <b>함께 되돌아간다</b>. 그러면 도난이 탐지돼도 훔친 토큰 패밀리가 그대로 살아남는다.
 *
 * <p>이 클래스를 별도 빈 + {@code REQUIRES_NEW} 로 둬서 무효화가 바깥 트랜잭션의 롤백과 무관하게
 * 즉시 커밋되도록 한다. (같은 클래스 안의 메서드를 self-invocation 하면 프록시를 타지 않아
 * 전파 설정이 적용되지 않으므로 반드시 별도 빈이어야 한다.)
 *
 * <p>skills/security/jwt-jwt-refresh-rotation.md 규칙 2·3·7
 */
@Service
public class TokenRevocationService {

    private static final Logger log = LoggerFactory.getLogger(TokenRevocationService.class);

    private final AuthTokenDao authTokenDao;
    private final Clock clock;

    public TokenRevocationService(AuthTokenDao authTokenDao, Clock clock) {
        this.authTokenDao = authTokenDao;
        this.clock = clock;
    }

    /**
     * 패밀리 전체 폐기 (규칙 3). 바깥 트랜잭션이 롤백돼도 이 폐기는 유지된다.
     *
     * @return 폐기된 토큰 수
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public int revokeFamily(UUID familyId, String reason) {
        int revoked = authTokenDao.revokeFamily(familyId, reason, OffsetDateTime.now(clock));
        log.warn("패밀리 폐기 완료: familyId={}, reason={}, 폐기된 토큰={}", familyId, reason, revoked);
        return revoked;
    }

    /**
     * 사용자의 모든 토큰 폐기 (규칙 7 — 로그아웃·보안 이벤트).
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public int revokeAllForUser(UUID userId, String reason) {
        int revoked = authTokenDao.revokeAllForUser(userId, reason, OffsetDateTime.now(clock));
        log.warn("사용자 토큰 전체 폐기: userId={}, reason={}, 폐기된 토큰={}", userId, reason, revoked);
        return revoked;
    }
}
