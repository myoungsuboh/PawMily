package com.petcare.userauth.domain;

import java.time.OffsetDateTime;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * AuthToken (ENT-01 / DENT-09) — User 애그리거트 소속.
 *
 * <p><b>스펙과의 차이 (의도적)</b>: 1_spack.md ENT-01 은 {@code accessToken}/{@code refreshToken} 을
 * 속성으로 나열하지만 원문을 저장하지 않는다.
 * <ul>
 *   <li>액세스 토큰은 저장 자체를 하지 않는다 — stateless JWT 이고 보관이 곧 유출 표면이다
 *       (skills/security/jwt-jwt-refresh-rotation.md 규칙 5)
 *   <li>리프레시 토큰은 SHA-256 해시만 저장한다 — DB 가 유출돼도 토큰을 그대로 못 쓴다 (규칙 4)
 * </ul>
 * 근거와 사용자 확인 대상은 _workspace/spec-conflicts.md 충돌 F 참조.
 *
 * <p>회전 모델 (규칙 1~3, 6):
 * <ul>
 *   <li>{@code familyId} — 한 번의 로그인에서 파생된 토큰 묶음. 재사용 탐지 시 패밀리 전체 폐기
 *   <li>{@code usedAt} — 회전으로 소비된 시각. 소비된 토큰이 다시 오면 도난 신호
 *   <li>{@code revokedAt} — 폐기 시각. 폐기된 토큰은 사용 불가
 *   <li>{@code absoluteExpiresAt} — 회전을 반복해도 넘길 수 없는 절대 만료
 * </ul>
 */
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthToken {

    private UUID id;
    private UUID userId;
    private UUID familyId;

    /** SHA-256 hex(64). 원문 저장 금지 (규칙 4). */
    private String refreshTokenHash;

    /** 이 리프레시 토큰 자체의 만료 (규칙 6). */
    private OffsetDateTime expiresAt;

    /** 패밀리의 절대 만료 — 회전과 무관 (규칙 6). */
    private OffsetDateTime absoluteExpiresAt;

    /** 회전으로 소비된 시각 (규칙 1). null 이면 미사용. */
    private OffsetDateTime usedAt;

    /** 폐기 시각 (규칙 2, 3, 7). null 이면 유효. */
    private OffsetDateTime revokedAt;

    /** 폐기 사유: ROTATED | REUSE_DETECTED | LOGOUT | FAMILY_REVOKED */
    private String revokedReason;

    private OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;
    private OffsetDateTime deletedAt;
    private UUID createdBy;
    private UUID updatedBy;
    private UUID deletedBy;

    /**
     * 지금 이 토큰으로 갱신이 가능한가.
     *
     * <p>소비됨(usedAt)·폐기됨(revokedAt)·만료됨 중 하나라도 해당하면 불가.
     */
    public boolean isUsable(OffsetDateTime now) {
        return usedAt == null
                && revokedAt == null
                && deletedAt == null
                && expiresAt.isAfter(now)
                && absoluteExpiresAt.isAfter(now);
    }

    /**
     * 도난 신호인가 — 이미 소비되었거나 폐기된 토큰이 다시 제시됨.
     *
     * <p>skills/security/jwt-jwt-refresh-rotation.md 규칙 2 (재사용 탐지).
     */
    public boolean isReuseAttempt() {
        return usedAt != null || revokedAt != null;
    }
}
