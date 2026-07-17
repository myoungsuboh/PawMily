package com.petcare.userauth.service;

import com.petcare.common.error.BusinessException;
import com.petcare.common.error.ErrorCode;
import com.petcare.userauth.dao.AuthTokenDao;
import com.petcare.userauth.dao.UserDao;
import com.petcare.userauth.domain.AuthToken;
import com.petcare.userauth.domain.SocialProvider;
import com.petcare.userauth.domain.User;
import com.petcare.userauth.domain.UserRole;
import com.petcare.userauth.service.social.SocialAccount;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 사용자 계정 + 토큰 영속화 (트랜잭션 경계).
 *
 * <p>skills/db/transaction-transaction-locking.md
 * <ul>
 *   <li>규칙 1: 트랜잭션 경계는 서비스 계층에
 *   <li>규칙 2·3: 트랜잭션은 짧게, 외부 호출은 경계 밖에서 —
 *       소셜 제공자 호출은 {@link AuthService} 가 이 클래스를 부르기 <b>전에</b> 끝낸다
 * </ul>
 */
@Service
public class UserAccountService {

    private static final Logger log = LoggerFactory.getLogger(UserAccountService.class);

    private final UserDao userDao;
    private final AuthTokenDao authTokenDao;
    private final JwtTokenProvider jwtTokenProvider;
    /** 폐기는 독립 트랜잭션이어야 한다 — {@link TokenRevocationService} 주석 참조. */
    private final TokenRevocationService tokenRevocationService;
    /** skills/backEnd/testing-junit-mockito.md 규칙 5: 시간 의존 코드는 Clock 주입. */
    private final Clock clock;

    public UserAccountService(
            UserDao userDao,
            AuthTokenDao authTokenDao,
            JwtTokenProvider jwtTokenProvider,
            TokenRevocationService tokenRevocationService,
            Clock clock) {
        this.userDao = userDao;
        this.authTokenDao = authTokenDao;
        this.jwtTokenProvider = jwtTokenProvider;
        this.tokenRevocationService = tokenRevocationService;
        this.clock = clock;
    }

    /**
     * 소셜 계정으로 로그인 완료 — 기존 사용자를 찾거나 새로 만들고 토큰을 발급한다.
     *
     * <p>도메인 이벤트 EVT-16 UserLoggedIn / (신규 시) 계정 생성에 해당.
     * 이벤트 발행은 Phase 12 알림 연동에서 추가한다.
     */
    @Transactional
    public TokenPair completeSocialLogin(SocialProvider provider, SocialAccount account) {
        User user = userDao.findBySocialAccount(provider, account.socialId())
                .orElseGet(() -> registerNewUser(provider, account));

        return issueTokensForNewSession(user);
    }

    /**
     * 신규 가입.
     *
     * <p>역할은 아직 정해지지 않았다 — story_06_2 에 따라 가입 직후 별도 화면에서 선택한다
     * (PUT /users/{userId}/role). 스펙상 role 은 NOT NULL 이므로 기본값으로 pet_owner 를 넣지 않고,
     * '아직 선택 안 함'을 표현할 값이 enum 에 없다는 점을 감안해 pet_owner 로 시작한 뒤
     * 역할 선택 화면에서 확정한다. → _workspace/spec-conflicts.md 충돌 H
     */
    private User registerNewUser(SocialProvider provider, SocialAccount account) {
        User user = User.builder()
                .id(UUID.randomUUID())
                .email(account.email())
                .socialProvider(provider)
                .socialId(account.socialId())
                .role(UserRole.PET_OWNER)
                .build();
        try {
            userDao.insert(user);
        } catch (org.springframework.dao.DuplicateKeyException e) {
            // 같은 이메일이 다른 소셜 제공자로 이미 가입된 경우
            // (2_ddd.md AGG-09 불변식 'email is unique' 를 DB 부분 유니크 인덱스가 강제)
            log.warn("이미 사용 중인 이메일로 소셜 가입 시도: provider={}", provider);
            throw new BusinessException(ErrorCode.INVALID_TOKEN, e);
        }
        log.info("신규 사용자 가입: userId={}, provider={}", user.getId(), provider);
        return user;
    }

    /**
     * 새 로그인 세션의 토큰 발급 — 새 패밀리를 연다.
     *
     * <p>jwt-refresh-rotation 규칙 3: 한 로그인에서 파생된 토큰은 같은 family 로 묶는다.
     */
    private TokenPair issueTokensForNewSession(User user) {
        OffsetDateTime now = OffsetDateTime.now(clock);
        UUID familyId = UUID.randomUUID();
        // 규칙 6: 절대 만료는 회전과 무관하게 로그인 시점 기준으로 고정된다
        OffsetDateTime absoluteExpiresAt = now.plus(jwtTokenProvider.refreshTtl());
        return issueTokens(user, familyId, absoluteExpiresAt, now);
    }

    /** 액세스 토큰 발급 + 리프레시 토큰 해시 저장. */
    TokenPair issueTokens(User user, UUID familyId, OffsetDateTime absoluteExpiresAt, OffsetDateTime now) {
        String accessToken = jwtTokenProvider.issueAccessToken(user.getId(), user.getRole());

        String rawRefreshToken = jwtTokenProvider.generateRefreshToken();
        OffsetDateTime refreshExpiresAt = now.plus(jwtTokenProvider.refreshTtl());
        // 회전해도 절대 만료를 넘길 수 없다 (규칙 6)
        if (refreshExpiresAt.isAfter(absoluteExpiresAt)) {
            refreshExpiresAt = absoluteExpiresAt;
        }

        AuthToken token = AuthToken.builder()
                .id(UUID.randomUUID())
                .userId(user.getId())
                .familyId(familyId)
                // 원문이 아닌 해시만 저장 (규칙 4)
                .refreshTokenHash(jwtTokenProvider.hashRefreshToken(rawRefreshToken))
                .expiresAt(refreshExpiresAt)
                .absoluteExpiresAt(absoluteExpiresAt)
                .build();
        authTokenDao.insert(token);

        return new TokenPair(user.getId(), accessToken, rawRefreshToken);
    }

    /**
     * 리프레시 토큰 회전.
     *
     * <p>jwt-refresh-rotation 규칙 1(회전) · 2(재사용 탐지) · 3(패밀리 무효화).
     */
    @Transactional
    public TokenPair rotate(String rawRefreshToken) {
        OffsetDateTime now = OffsetDateTime.now(clock);
        String hash = jwtTokenProvider.hashRefreshToken(rawRefreshToken);

        AuthToken token = authTokenDao.findByRefreshTokenHash(hash)
                .orElseThrow(() -> new BusinessException(ErrorCode.AUTH_REQUIRED));

        // 규칙 2: 이미 소비/폐기된 토큰이 다시 왔다 = 도난 신호
        // 규칙 3: 토큰 하나가 아니라 패밀리 전체를 무효화한다
        //
        // ⚠️ 폐기는 반드시 별도 트랜잭션(REQUIRES_NEW)에서 해야 한다.
        //    아래에서 던지는 예외가 이 메서드의 트랜잭션을 롤백시키는데, 같은 트랜잭션에서 폐기하면
        //    무효화까지 함께 되돌아가 도난 토큰이 살아남는다. (E2E 검증에서 실제로 발견된 버그)
        if (token.isReuseAttempt()) {
            int revoked = tokenRevocationService.revokeFamily(token.getFamilyId(), "REUSE_DETECTED");
            // skills/security/audit_log-audit-logging.md / spring-security 규칙 5: 보안 이벤트는 감사 로그로
            log.error("리프레시 토큰 재사용 탐지 — 패밀리 무효화: userId={}, familyId={}, 폐기된 토큰={}",
                    token.getUserId(), token.getFamilyId(), revoked);
            throw new BusinessException(ErrorCode.AUTH_REQUIRED);
        }

        if (!token.isUsable(now)) {
            log.warn("만료된 리프레시 토큰: userId={}", token.getUserId());
            throw new BusinessException(ErrorCode.AUTH_REQUIRED);
        }

        // 규칙 1: 1회용 — 조건부 UPDATE 로 원자적으로 소비한다.
        // 동시에 두 요청이 같은 토큰을 쓰면 한쪽만 1행을 갱신하고 다른 쪽은 0행을 받는다.
        if (authTokenDao.markUsed(token.getId(), now) == 0) {
            // 경합에서 졌다 = 같은 토큰이 동시에 두 번 쓰였다 → 도난으로 간주 (규칙 2)
            // 여기서도 폐기는 별도 트랜잭션이어야 롤백에 휩쓸리지 않는다
            tokenRevocationService.revokeFamily(token.getFamilyId(), "REUSE_DETECTED");
            log.error("리프레시 토큰 동시 사용 탐지 — 패밀리 무효화: userId={}, familyId={}",
                    token.getUserId(), token.getFamilyId());
            throw new BusinessException(ErrorCode.AUTH_REQUIRED);
        }

        User user = userDao.findById(token.getUserId())
                .orElseThrow(() -> new BusinessException(ErrorCode.AUTH_REQUIRED));

        // 같은 패밀리·같은 절대 만료를 유지한 채 새 토큰 발급
        return issueTokens(user, token.getFamilyId(), token.getAbsoluteExpiresAt(), now);
    }

    /**
     * 역할 선택 (PUT /api/v1/users/{userId}/role — story_06_2).
     *
     * <p>skills/security/spring-security-security-backend.md 규칙 5:
     * "권한 변경 등 보안 이벤트는 감사 로그에 기록한다"
     */
    @Transactional
    public User changeRole(UUID userId, UserRole newRole) {
        User user = userDao.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));

        int updated = userDao.updateRole(userId, newRole.value(), userId);
        if (updated == 0) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }

        log.info("역할 변경: userId={}, {} -> {}", userId, user.getRole().value(), newRole.value());
        user.setRole(newRole);
        return user;
    }
}
