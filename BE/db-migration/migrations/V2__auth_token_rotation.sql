-- =============================================================================
-- V2__auth_token_rotation.sql — AuthToken 회전/재사용 탐지 구조로 재정의
--
-- 근거: skills/security/jwt-jwt-refresh-rotation.md
--   규칙 1 회전(Rotation)       — 리프레시 토큰은 사용 시마다 교체, 이전 토큰 즉시 폐기, 1회용
--   규칙 2 재사용 탐지          — 폐기된 토큰 재등장 시 도난 신호로 차단
--   규칙 3 패밀리 무효화        — 같은 로그인 세션 파생 토큰을 family 로 묶고, 재사용 시 패밀리 전체 무효화
--   규칙 4 해시 저장            — 원문이 아니라 SHA-256 해시만 저장
--   규칙 5 저장 위치 분리       — 액세스 토큰은 클라이언트 메모리. 서버는 저장하지 않는다
--   규칙 6 짧은 TTL + 절대 만료 — 미사용 토큰의 절대 만료 시각을 별도로 둔다
--
-- ⚠️ 1_spack.md ENT-01 / 2_ddd.md DENT-09 의 AuthToken 은 accessToken·refreshToken 을
--    속성으로 나열하지만, 이는 '원문 저장'을 뜻하는 것으로 읽으면 위 규칙 4·5 와 정면 충돌한다.
--    CLAUDE.md 규칙 4("skills/ 규칙을 따르고 절대 위반하지 마세요")에 따라 skills 를 우선 적용:
--      - access_token  : 컬럼 제거 (stateless JWT — 서버가 보관할 이유가 없고, 보관 자체가 유출 표면)
--      - refresh_token : 원문 제거 → refresh_token_hash (SHA-256 hex 64자) 로 대체
--    → _workspace/spec-conflicts.md 충돌 F 에 기록. Phase 2 STOP 에서 사용자 확인 대상.
--
-- 참고: flyway 규칙 3("DROP 과 배포를 같은 릴리즈에서 동시에 하지 않는다")은 배포된 구버전
--    애플리케이션이 해당 컬럼을 참조하는 상황을 막기 위한 것이다. V1 은 어떤 환경에도 배포된 적이
--    없고 이 컬럼들을 읽는 애플리케이션 코드가 아직 존재하지 않으므로(Phase 1 은 골격만 생성)
--    이 DROP 에는 해당 위험이 없다.
-- =============================================================================

-- 액세스 토큰은 서버에 저장하지 않는다 (규칙 5)
ALTER TABLE auth_tokens DROP COLUMN access_token;

-- 리프레시 토큰 원문 저장 금지 → 해시만 (규칙 4)
-- (이 컬럼에 걸려 있던 ix_auth_tokens_refresh 인덱스도 함께 제거된다)
ALTER TABLE auth_tokens DROP COLUMN refresh_token;
ALTER TABLE auth_tokens ADD COLUMN refresh_token_hash CHAR(64) NOT NULL;

-- 패밀리: 같은 로그인 세션에서 파생된 토큰들의 묶음 (규칙 3)
ALTER TABLE auth_tokens ADD COLUMN family_id UUID NOT NULL;

-- 회전 상태 (규칙 1) / 재사용 탐지 (규칙 2)
--   used_at    : 회전으로 소비됨. 소비된 토큰이 다시 오면 도난 신호
--   revoked_at : 폐기됨 (재사용 탐지·로그아웃·패밀리 무효화)
ALTER TABLE auth_tokens ADD COLUMN used_at    TIMESTAMPTZ;
ALTER TABLE auth_tokens ADD COLUMN revoked_at TIMESTAMPTZ;
ALTER TABLE auth_tokens ADD COLUMN revoked_reason VARCHAR(30);

-- 절대 만료: 회전을 반복해도 이 시각을 넘기면 재로그인 (규칙 6)
ALTER TABLE auth_tokens ADD COLUMN absolute_expires_at TIMESTAMPTZ NOT NULL;

ALTER TABLE auth_tokens
    ADD CONSTRAINT ck_auth_tokens_revoked_reason
        CHECK (revoked_reason IS NULL OR revoked_reason IN ('ROTATED', 'REUSE_DETECTED', 'LOGOUT', 'FAMILY_REVOKED'));

-- 해시는 전역 유일 (재사용 탐지의 조회 키)
CREATE UNIQUE INDEX ux_auth_tokens_hash   ON auth_tokens (refresh_token_hash);
-- 패밀리 단위 일괄 폐기 조회 (규칙 3)
CREATE        INDEX ix_auth_tokens_family ON auth_tokens (family_id);
-- 만료 토큰 정리 배치 (soft-delete-audit 규칙 7: 무한 증식 방지)
CREATE        INDEX ix_auth_tokens_expiry ON auth_tokens (absolute_expires_at);

COMMENT ON COLUMN auth_tokens.refresh_token_hash  IS 'SHA-256 hex(64). 원문 저장 금지 — jwt-refresh-rotation 규칙 4';
COMMENT ON COLUMN auth_tokens.family_id           IS '같은 로그인 세션 파생 토큰의 묶음 — 규칙 3 패밀리 무효화';
COMMENT ON COLUMN auth_tokens.used_at             IS '회전으로 소비된 시각. NOT NULL 인 토큰이 재사용되면 도난 — 규칙 1,2';
COMMENT ON COLUMN auth_tokens.absolute_expires_at IS '회전과 무관한 절대 만료 — 규칙 6';
