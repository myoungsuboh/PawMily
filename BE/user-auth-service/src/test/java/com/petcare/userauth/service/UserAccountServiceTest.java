package com.petcare.userauth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.petcare.common.error.BusinessException;
import com.petcare.common.error.ErrorCode;
import com.petcare.userauth.config.JwtProperties;
import com.petcare.userauth.dao.AuthTokenDao;
import com.petcare.userauth.dao.UserDao;
import com.petcare.userauth.domain.AuthToken;
import com.petcare.userauth.domain.SocialProvider;
import com.petcare.userauth.domain.User;
import com.petcare.userauth.domain.UserRole;
import com.petcare.userauth.service.social.SocialAccount;
import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * UserAccountService 단위 테스트.
 *
 * <p>skills/backEnd/testing-junit-mockito.md 규칙 2 (Mockito given/when/then), 규칙 5 (Clock 주입).
 *
 * <p>검증 대상은 skills/security/jwt-jwt-refresh-rotation.md 의 핵심 규칙:
 * 회전(1) · 재사용 탐지(2) · 패밀리 무효화(3) · 해시 저장(4) · 절대 만료(6)
 */
@ExtendWith(MockitoExtension.class)
class UserAccountServiceTest {

    private static final Instant NOW = Instant.parse("2026-07-17T00:00:00Z");
    private static final String SECRET = "test-secret-key-that-is-at-least-32-bytes-long!!";

    @Mock private UserDao userDao;
    @Mock private AuthTokenDao authTokenDao;
    @Mock private TokenRevocationService tokenRevocationService;

    private Clock clock;
    private JwtTokenProvider jwtTokenProvider;
    private UserAccountService service;

    @BeforeEach
    void setUp() {
        clock = Clock.fixed(NOW, ZoneOffset.UTC);
        jwtTokenProvider = new JwtTokenProvider(new JwtProperties(SECRET, 1800, 1209600), clock);
        service = new UserAccountService(userDao, authTokenDao, jwtTokenProvider, tokenRevocationService, clock);
    }

    private User user() {
        return User.builder()
                .id(UUID.randomUUID())
                .email("owner@test.local")
                .socialProvider(SocialProvider.GOOGLE)
                .socialId("1001")
                .role(UserRole.PET_OWNER)
                .build();
    }

    @Nested
    @DisplayName("소셜 로그인")
    class SocialLogin {

        @Test
        @DisplayName("기존 사용자면 새로 만들지 않고 토큰만 발급한다")
        void reusesExistingUser() {
            User existing = user();
            given(userDao.findBySocialAccount(SocialProvider.GOOGLE, "1001")).willReturn(Optional.of(existing));

            TokenPair pair = service.completeSocialLogin(
                    SocialProvider.GOOGLE, new SocialAccount("1001", "owner@test.local"));

            assertThat(pair.userId()).isEqualTo(existing.getId());
            verify(userDao, never()).insert(any());
        }

        @Test
        @DisplayName("신규 사용자면 계정을 만들고 토큰을 발급한다")
        void registersNewUser() {
            given(userDao.findBySocialAccount(SocialProvider.KAKAO, "2002")).willReturn(Optional.empty());

            TokenPair pair = service.completeSocialLogin(
                    SocialProvider.KAKAO, new SocialAccount("2002", "new@test.local"));

            ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
            verify(userDao).insert(captor.capture());
            User created = captor.getValue();
            assertThat(created.getEmail()).isEqualTo("new@test.local");
            assertThat(created.getSocialProvider()).isEqualTo(SocialProvider.KAKAO);
            assertThat(pair.accessToken()).isNotBlank();
            assertThat(pair.refreshToken()).isNotBlank();
        }

        @Test
        @DisplayName("규칙 4: 저장되는 것은 해시이고 리프레시 토큰 원문은 DB 에 남지 않는다")
        void storesOnlyHashNotRawToken() {
            User existing = user();
            given(userDao.findBySocialAccount(any(), any())).willReturn(Optional.of(existing));

            TokenPair pair = service.completeSocialLogin(
                    SocialProvider.GOOGLE, new SocialAccount("1001", "owner@test.local"));

            ArgumentCaptor<AuthToken> captor = ArgumentCaptor.forClass(AuthToken.class);
            verify(authTokenDao).insert(captor.capture());
            AuthToken saved = captor.getValue();

            // 저장된 값은 원문이 아니라 해시
            assertThat(saved.getRefreshTokenHash())
                    .isNotEqualTo(pair.refreshToken())
                    .isEqualTo(jwtTokenProvider.hashRefreshToken(pair.refreshToken()))
                    .hasSize(64);
            // 규칙 3: 새 로그인은 새 패밀리를 연다
            assertThat(saved.getFamilyId()).isNotNull();
            // 규칙 6: 절대 만료가 설정된다
            assertThat(saved.getAbsoluteExpiresAt()).isEqualTo(OffsetDateTime.ofInstant(NOW, ZoneOffset.UTC).plusDays(14));
        }
    }

    @Nested
    @DisplayName("리프레시 토큰 회전")
    class Rotation {

        private AuthToken usableToken(UUID userId, UUID familyId, String rawToken) {
            OffsetDateTime now = OffsetDateTime.ofInstant(NOW, ZoneOffset.UTC);
            return AuthToken.builder()
                    .id(UUID.randomUUID())
                    .userId(userId)
                    .familyId(familyId)
                    .refreshTokenHash(jwtTokenProvider.hashRefreshToken(rawToken))
                    .expiresAt(now.plusDays(14))
                    .absoluteExpiresAt(now.plusDays(14))
                    .build();
        }

        @Test
        @DisplayName("규칙 1: 회전 시 기존 토큰은 소비 처리되고 새 토큰이 발급된다")
        void rotatesToken() {
            User u = user();
            UUID familyId = UUID.randomUUID();
            String raw = "raw-refresh-token";
            AuthToken existing = usableToken(u.getId(), familyId, raw);

            given(authTokenDao.findByRefreshTokenHash(jwtTokenProvider.hashRefreshToken(raw)))
                    .willReturn(Optional.of(existing));
            given(authTokenDao.markUsed(eq(existing.getId()), any())).willReturn(1);
            given(userDao.findById(u.getId())).willReturn(Optional.of(u));

            TokenPair pair = service.rotate(raw);

            // 기존 토큰 소비 (규칙 1: 1회용)
            verify(authTokenDao).markUsed(eq(existing.getId()), any());
            // 새 토큰은 원래와 달라야 한다
            assertThat(pair.refreshToken()).isNotEqualTo(raw);

            ArgumentCaptor<AuthToken> captor = ArgumentCaptor.forClass(AuthToken.class);
            verify(authTokenDao).insert(captor.capture());
            // 규칙 3: 같은 패밀리를 유지한다
            assertThat(captor.getValue().getFamilyId()).isEqualTo(familyId);
            // 규칙 6: 절대 만료는 회전해도 연장되지 않는다
            assertThat(captor.getValue().getAbsoluteExpiresAt()).isEqualTo(existing.getAbsoluteExpiresAt());
        }

        @Test
        @DisplayName("규칙 2,3: 이미 소비된 토큰을 다시 쓰면 패밀리 전체를 무효화하고 거부한다")
        void detectsReuseAndRevokesFamily() {
            User u = user();
            UUID familyId = UUID.randomUUID();
            String raw = "stolen-token";
            AuthToken used = usableToken(u.getId(), familyId, raw);
            // 이미 회전으로 소비된 토큰 = 도난 신호
            used.setUsedAt(OffsetDateTime.ofInstant(NOW, ZoneOffset.UTC).minusMinutes(5));

            given(authTokenDao.findByRefreshTokenHash(jwtTokenProvider.hashRefreshToken(raw)))
                    .willReturn(Optional.of(used));

            assertThatThrownBy(() -> service.rotate(raw))
                    .isInstanceOf(BusinessException.class)
                    .satisfies(e -> assertThat(((BusinessException) e).errorCode())
                            .isEqualTo(ErrorCode.AUTH_REQUIRED));

            // 규칙 3: 토큰 하나가 아니라 패밀리 전체를 무효화
            verify(tokenRevocationService).revokeFamily(eq(familyId), eq("REUSE_DETECTED"));
            // 새 토큰을 발급해서는 안 된다
            verify(authTokenDao, never()).insert(any());
        }

        @Test
        @DisplayName("규칙 2,3: 폐기된 토큰을 쓰면 패밀리를 무효화하고 거부한다")
        void detectsRevokedTokenReuse() {
            User u = user();
            UUID familyId = UUID.randomUUID();
            String raw = "revoked-token";
            AuthToken revoked = usableToken(u.getId(), familyId, raw);
            revoked.setRevokedAt(OffsetDateTime.ofInstant(NOW, ZoneOffset.UTC).minusMinutes(1));
            revoked.setRevokedReason("LOGOUT");

            given(authTokenDao.findByRefreshTokenHash(jwtTokenProvider.hashRefreshToken(raw)))
                    .willReturn(Optional.of(revoked));

            assertThatThrownBy(() -> service.rotate(raw)).isInstanceOf(BusinessException.class);

            verify(tokenRevocationService).revokeFamily(eq(familyId), eq("REUSE_DETECTED"));
            verify(authTokenDao, never()).insert(any());
        }

        @Test
        @DisplayName("규칙 1,2: 동시에 같은 토큰을 쓰면(경합 패배) 도난으로 보고 패밀리를 무효화한다")
        void treatsLostRaceAsReuse() {
            User u = user();
            UUID familyId = UUID.randomUUID();
            String raw = "concurrent-token";
            AuthToken existing = usableToken(u.getId(), familyId, raw);

            given(authTokenDao.findByRefreshTokenHash(jwtTokenProvider.hashRefreshToken(raw)))
                    .willReturn(Optional.of(existing));
            // 조건부 UPDATE 가 0행 → 다른 요청이 먼저 소비했다
            given(authTokenDao.markUsed(eq(existing.getId()), any())).willReturn(0);

            assertThatThrownBy(() -> service.rotate(raw)).isInstanceOf(BusinessException.class);

            verify(tokenRevocationService).revokeFamily(eq(familyId), eq("REUSE_DETECTED"));
            verify(authTokenDao, never()).insert(any());
        }

        @Test
        @DisplayName("규칙 6: 절대 만료를 지난 토큰은 거부한다")
        void rejectsTokenPastAbsoluteExpiry() {
            User u = user();
            OffsetDateTime now = OffsetDateTime.ofInstant(NOW, ZoneOffset.UTC);
            String raw = "expired-token";
            AuthToken expired = AuthToken.builder()
                    .id(UUID.randomUUID())
                    .userId(u.getId())
                    .familyId(UUID.randomUUID())
                    .refreshTokenHash(jwtTokenProvider.hashRefreshToken(raw))
                    .expiresAt(now.plusDays(1))
                    // 절대 만료가 이미 지남 — 회전을 아무리 해도 재로그인해야 한다
                    .absoluteExpiresAt(now.minusSeconds(1))
                    .build();

            given(authTokenDao.findByRefreshTokenHash(jwtTokenProvider.hashRefreshToken(raw)))
                    .willReturn(Optional.of(expired));

            assertThatThrownBy(() -> service.rotate(raw)).isInstanceOf(BusinessException.class);

            // 만료는 도난이 아니므로 패밀리를 무효화하지 않는다
            verify(tokenRevocationService, never()).revokeFamily(any(), any());
            verify(authTokenDao, never()).insert(any());
        }

        @Test
        @DisplayName("존재하지 않는 리프레시 토큰은 401 로 거부한다")
        void rejectsUnknownToken() {
            given(authTokenDao.findByRefreshTokenHash(any())).willReturn(Optional.empty());

            assertThatThrownBy(() -> service.rotate("never-issued"))
                    .isInstanceOf(BusinessException.class)
                    .satisfies(e -> assertThat(((BusinessException) e).errorCode())
                            .isEqualTo(ErrorCode.AUTH_REQUIRED));
        }
    }

    @Nested
    @DisplayName("역할 선택")
    class RoleChange {

        @Test
        @DisplayName("역할을 변경하고 변경된 사용자를 반환한다")
        void changesRole() {
            User u = user();
            given(userDao.findById(u.getId())).willReturn(Optional.of(u));
            given(userDao.updateRole(u.getId(), "pet_sitter", u.getId())).willReturn(1);

            User updated = service.changeRole(u.getId(), UserRole.PET_SITTER);

            assertThat(updated.getRole()).isEqualTo(UserRole.PET_SITTER);
        }

        @Test
        @DisplayName("없는 사용자면 404 USER_NOT_FOUND")
        void rejectsUnknownUser() {
            UUID unknown = UUID.randomUUID();
            given(userDao.findById(unknown)).willReturn(Optional.empty());

            assertThatThrownBy(() -> service.changeRole(unknown, UserRole.PET_SITTER))
                    .isInstanceOf(BusinessException.class)
                    .satisfies(e -> assertThat(((BusinessException) e).errorCode())
                            .isEqualTo(ErrorCode.USER_NOT_FOUND));
        }
    }
}
