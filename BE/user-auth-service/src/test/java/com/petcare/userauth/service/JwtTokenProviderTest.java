package com.petcare.userauth.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.petcare.userauth.config.JwtProperties;
import com.petcare.userauth.domain.UserRole;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * JwtTokenProvider 단위 테스트.
 *
 * <p>검증 대상: skills/security/jwt-jwt-refresh-rotation.md 규칙 4(해시 저장), 규칙 6(TTL 상한)
 * <p>skills/backEnd/testing-junit-mockito.md 규칙 5: Clock 을 고정해 만료를 결정적으로 검증한다.
 */
class JwtTokenProviderTest {

    private static final String SECRET = "test-secret-key-that-is-at-least-32-bytes-long!!";
    private static final Instant NOW = Instant.parse("2026-07-17T00:00:00Z");

    private JwtTokenProvider providerAt(Instant instant) {
        return new JwtTokenProvider(
                new JwtProperties(SECRET, 1800, 1209600), Clock.fixed(instant, ZoneOffset.UTC));
    }

    private JwtTokenProvider provider() {
        return providerAt(NOW);
    }

    @Test
    @DisplayName("액세스 토큰에 userId(sub)와 role 클레임이 담기고 다시 파싱된다")
    void issuesAndParsesAccessToken() {
        JwtTokenProvider provider = provider();
        UUID userId = UUID.randomUUID();

        String token = provider.issueAccessToken(userId, UserRole.PET_SITTER);
        var claims = provider.parseAccessToken(token);

        assertThat(claims).isPresent();
        assertThat(claims.get().getSubject()).isEqualTo(userId.toString());
        // wire value 는 소문자 (1_spack.md ENT-18)
        assertThat(claims.get().get("role", String.class)).isEqualTo("pet_sitter");
    }

    @Test
    @DisplayName("다른 키로 서명된 토큰은 거부된다")
    void rejectsTokenSignedWithDifferentKey() {
        JwtTokenProvider issuer = provider();
        JwtTokenProvider other = new JwtTokenProvider(
                new JwtProperties("completely-different-secret-key-32bytes-long!!", 1800, 1209600),
                Clock.fixed(NOW, ZoneOffset.UTC));

        String token = issuer.issueAccessToken(UUID.randomUUID(), UserRole.PET_OWNER);

        assertThat(other.parseAccessToken(token)).isEmpty();
    }

    @Test
    @DisplayName("변조된 토큰은 거부된다")
    void rejectsTamperedToken() {
        JwtTokenProvider provider = provider();
        String token = provider.issueAccessToken(UUID.randomUUID(), UserRole.PET_OWNER);

        // 페이로드 한 글자를 바꾸면 서명이 깨진다
        String tampered = token.substring(0, token.length() - 3) + "abc";

        assertThat(provider.parseAccessToken(tampered)).isEmpty();
    }

    @Test
    @DisplayName("규칙 6: TTL(30분)이 지난 액세스 토큰은 거부된다")
    void rejectsExpiredAccessToken() {
        // 발급 시점의 Clock
        JwtTokenProvider issuer = providerAt(NOW);
        String token = issuer.issueAccessToken(UUID.randomUUID(), UserRole.PET_OWNER);

        // 30분 + 1초 뒤의 Clock 으로 검증 → 만료
        JwtTokenProvider later = providerAt(NOW.plusSeconds(1801));
        assertThat(later.parseAccessToken(token)).isEmpty();

        // 29분 뒤에는 아직 유효
        JwtTokenProvider stillValid = providerAt(NOW.plusSeconds(1740));
        assertThat(stillValid.parseAccessToken(token)).isPresent();
    }

    @Test
    @DisplayName("리프레시 토큰은 매번 다른 값이 생성된다")
    void generatesUniqueRefreshTokens() {
        JwtTokenProvider provider = provider();

        String a = provider.generateRefreshToken();
        String b = provider.generateRefreshToken();

        assertThat(a).isNotEqualTo(b);
        // 256비트 → base64url(패딩 없음)로 43자
        assertThat(a).hasSize(43);
    }

    @Test
    @DisplayName("규칙 4: 리프레시 토큰 해시는 SHA-256 hex(64) 이고 원문을 포함하지 않는다")
    void hashesRefreshToken() {
        JwtTokenProvider provider = provider();
        String raw = provider.generateRefreshToken();

        String hash = provider.hashRefreshToken(raw);

        assertThat(hash).hasSize(64).matches("[0-9a-f]{64}");
        // DB 가 유출돼도 원문을 복원할 수 없어야 한다
        assertThat(hash).doesNotContain(raw);
        // 같은 입력 → 같은 해시 (조회 키로 쓸 수 있어야 함)
        assertThat(provider.hashRefreshToken(raw)).isEqualTo(hash);
        // 다른 입력 → 다른 해시
        assertThat(provider.hashRefreshToken(provider.generateRefreshToken())).isNotEqualTo(hash);
    }

    @Test
    @DisplayName("규칙 6: 액세스 토큰 TTL 이 30분을 넘으면 기동을 거부한다")
    void rejectsAccessTtlOverThirtyMinutes() {
        assertThatThrownBy(() -> new JwtProperties(SECRET, 1801, 1209600))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("30분");
    }

    @Test
    @DisplayName("규칙 6: 리프레시 토큰 TTL 이 14일을 넘으면 기동을 거부한다")
    void rejectsRefreshTtlOverFourteenDays() {
        assertThatThrownBy(() -> new JwtProperties(SECRET, 1800, 1209601))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("14일");
    }
}
