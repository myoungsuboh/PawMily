-- =============================================================================
-- V3 — Phase 9 어드버서리얼 리뷰 후속: 체크인/체크아웃·산책 시작 중복을 DB 레벨에서 원천 차단
--
-- 서비스는 EXISTS/조회로 중복을 먼저 거르지만(READ COMMITTED), 동시 요청은 서로의 미커밋
-- INSERT 를 못 봐 TOCTOU 로 중복 레코드가 생길 수 있다. 부분 UNIQUE 인덱스를 백스톱으로 두고,
-- 서비스는 유니크 위반(DuplicateKeyException)을 해당 에러코드로 변환한다.
-- (soft-delete 규칙: deleted_at IS NULL 행에만 적용)
-- =============================================================================

-- 예약당 CHECKIN 1건 · CHECKOUT 1건 (POL-08)
CREATE UNIQUE INDEX IF NOT EXISTS ux_checkin_booking_type
    ON checkin_checkout_records (care_booking_id, type)
    WHERE deleted_at IS NULL;

-- 예약당 진행 중(IN_PROGRESS) 산책은 최대 1건 (POL-13)
CREATE UNIQUE INDEX IF NOT EXISTS ux_walk_in_progress
    ON walk_records (care_booking_id)
    WHERE status = 'IN_PROGRESS' AND deleted_at IS NULL;
