-- =============================================================================
-- V1__init_schema.sql — 펫돌봄 초기 스키마 (DB-01 주 데이터베이스 / PostgreSQL)
--
-- 00-ORCHESTRATOR Task 1.3 / 설계 근거: _workspace/db_schema.json
--
-- 적용 skills:
--   skills/db/flyway-db-migration-flyway.md    규칙 1 (V{버전}__{설명}.sql), 규칙 2 (적용 후 수정 금지)
--   skills/db/er-er-modeling.md                규칙 1 (snake_case 복수형), 2 (UUID PK), 3 (3NF), 4 (FK 제약 선언), 5 (중간 테이블)
--   skills/db/snake_case-db-common-conventions.md  규칙 1~6 (네이밍/공통컬럼/타입)
--   skills/db/soft-delete-soft-delete-audit.md 규칙 1 (논리삭제), 2 (감사컬럼), 3 (자동갱신), 5 (부분 유니크)
--
-- ⚠️ 이 파일은 한 번 적용된 뒤에는 절대 수정하지 않습니다 (flyway 규칙 2 — 체크섬 불일치 방지).
--    스키마 변경은 V2__, V3__ … 새 파일로 추가하세요.
-- =============================================================================

-- ── 확장 ──────────────────────────────────────────────────────────────────────
-- gen_random_uuid() (PostgreSQL 13+ core)
CREATE EXTENSION IF NOT EXISTS pgcrypto;
-- Phase 9 Task 9.1 (db/postgis-postgis-spatial-data.md) 산책 경로 공간 데이터 대비
CREATE EXTENSION IF NOT EXISTS postgis;

-- ── 감사 컬럼 자동 갱신 트리거 (soft-delete-audit 규칙 3) ─────────────────────
-- "updated_at 같은 값은 수동 갱신에 의존하지 말고 DB 트리거로 자동 채운다"
CREATE OR REPLACE FUNCTION set_updated_at()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = now();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;


-- =============================================================================
-- 사용자 컨텍스트 (CTX-06) — user-auth-service
-- =============================================================================

-- User (ENT-18 / AGG-09)
CREATE TABLE users (
    id               UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    email            VARCHAR(320) NOT NULL,
    social_provider  VARCHAR(20)  NOT NULL,
    social_id        VARCHAR(255) NOT NULL,
    role             VARCHAR(20)  NOT NULL,
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at       TIMESTAMPTZ  NOT NULL DEFAULT now(),
    deleted_at       TIMESTAMPTZ,
    created_by       UUID,
    updated_by       UUID,
    deleted_by       UUID,
    CONSTRAINT ck_users_social_provider CHECK (social_provider IN ('KAKAO', 'GOOGLE')),
    CONSTRAINT ck_users_role            CHECK (role IN ('pet_owner', 'pet_sitter', 'admin')),
    CONSTRAINT ck_users_email_format    CHECK (email ~ '^[^@[:space:]]+@[^@[:space:]]+\.[^@[:space:]]+$')
);
COMMENT ON TABLE  users IS '서비스 사용자 계정 정보 (ENT-18 / AGG-09)';
COMMENT ON COLUMN users.role IS '1_spack.md 채택 — 소문자 enum (_workspace/spec-conflicts.md 충돌 D)';

-- 유니크는 활성 레코드 한정 (soft-delete-audit 규칙 5) — 2_ddd AGG-09 'email is unique'
CREATE UNIQUE INDEX ux_users_email        ON users (email)                       WHERE deleted_at IS NULL;
CREATE UNIQUE INDEX ux_users_social       ON users (social_provider, social_id)  WHERE deleted_at IS NULL;
CREATE        INDEX ix_users_role         ON users (role)                        WHERE deleted_at IS NULL;
CREATE TRIGGER tg_users_updated_at BEFORE UPDATE ON users FOR EACH ROW EXECUTE FUNCTION set_updated_at();


-- AuthToken (ENT-01 / DENT-09)
CREATE TABLE auth_tokens (
    id             UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id        UUID        NOT NULL,
    access_token   TEXT        NOT NULL,
    refresh_token  TEXT        NOT NULL,
    expires_at     TIMESTAMPTZ NOT NULL,
    created_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at     TIMESTAMPTZ,
    created_by     UUID,
    updated_by     UUID,
    deleted_by     UUID,
    CONSTRAINT fk_auth_tokens_user FOREIGN KEY (user_id) REFERENCES users (id)
);
COMMENT ON TABLE auth_tokens IS '액세스/리프레시 토큰 (ENT-01 / DENT-09)';

CREATE INDEX ix_auth_tokens_user    ON auth_tokens (user_id)       WHERE deleted_at IS NULL;
CREATE INDEX ix_auth_tokens_refresh ON auth_tokens (refresh_token) WHERE deleted_at IS NULL;
CREATE TRIGGER tg_auth_tokens_updated_at BEFORE UPDATE ON auth_tokens FOR EACH ROW EXECUTE FUNCTION set_updated_at();


-- =============================================================================
-- 펫 관리 컨텍스트 (CTX-09) — pet-service
-- =============================================================================

-- Pet (ENT-10 / AGG-08)
CREATE TABLE pets (
    id                 UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    owner_id           UUID         NOT NULL,
    name               VARCHAR(20)  NOT NULL,
    species            VARCHAR(50)  NOT NULL,
    breed              VARCHAR(50),
    birth_date         DATE         NOT NULL,
    gender             VARCHAR(10)  NOT NULL,
    neutered           BOOLEAN      NOT NULL,
    personality        VARCHAR(255),
    walk_habits        VARCHAR(255),
    notes              VARCHAR(500),
    medical_history    VARCHAR(500),
    profile_image_url  TEXT,
    created_at         TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at         TIMESTAMPTZ  NOT NULL DEFAULT now(),
    deleted_at         TIMESTAMPTZ,
    created_by         UUID,
    updated_by         UUID,
    deleted_by         UUID,
    CONSTRAINT fk_pets_owner        FOREIGN KEY (owner_id) REFERENCES users (id),
    CONSTRAINT ck_pets_gender       CHECK (gender IN ('MALE', 'FEMALE', 'UNKNOWN')),
    -- 2_ddd AGG-08 불변식: name is not empty / species is not empty
    CONSTRAINT ck_pets_name_not_empty    CHECK (length(trim(name)) > 0),
    CONSTRAINT ck_pets_species_not_empty CHECK (length(trim(species)) > 0)
);
COMMENT ON TABLE pets IS '펫 기본 정보 및 건강 기록 (ENT-10 / AGG-08)';

-- POL-07 중복 펫 등록 방지 + 2_ddd AGG-08 'name, species, userId combination is unique'
CREATE UNIQUE INDEX ux_pets_owner_name_species ON pets (owner_id, name, species) WHERE deleted_at IS NULL;
CREATE        INDEX ix_pets_owner              ON pets (owner_id)                WHERE deleted_at IS NULL;
CREATE TRIGGER tg_pets_updated_at BEFORE UPDATE ON pets FOR EACH ROW EXECUTE FUNCTION set_updated_at();


-- =============================================================================
-- 시터 관리 컨텍스트 (CTX-07) — sitter-service
-- =============================================================================

-- Sitter (ENT-17 / AGG-10)
CREATE TABLE sitters (
    id                 UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id            UUID         NOT NULL,
    name               VARCHAR(50)  NOT NULL,
    profile_image_url  TEXT,
    experience         VARCHAR(255) NOT NULL,
    care_style         VARCHAR(500),
    location           VARCHAR(100) NOT NULL,
    status             VARCHAR(20)  NOT NULL,
    created_at         TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at         TIMESTAMPTZ  NOT NULL DEFAULT now(),
    deleted_at         TIMESTAMPTZ,
    created_by         UUID,
    updated_by         UUID,
    deleted_by         UUID,
    CONSTRAINT fk_sitters_user  FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT ck_sitters_status CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED'))
);
COMMENT ON TABLE  sitters IS '펫시터 프로필 및 활동 정보 (ENT-17 / AGG-10)';
COMMENT ON COLUMN sitters.status IS '1_spack.md 채택 (_workspace/spec-conflicts.md 충돌 D)';

-- 2_ddd AGG-10 불변식 'userId is unique'
CREATE UNIQUE INDEX ux_sitters_user            ON sitters (user_id)            WHERE deleted_at IS NULL;
-- POL-17 시터 검색 2초 이내
CREATE        INDEX ix_sitters_location_status ON sitters (location, status)   WHERE deleted_at IS NULL;
CREATE        INDEX ix_sitters_status          ON sitters (status)             WHERE deleted_at IS NULL;
CREATE TRIGGER tg_sitters_updated_at BEFORE UPDATE ON sitters FOR EACH ROW EXECUTE FUNCTION set_updated_at();


-- Sitter.availablePetTypes (array → 3NF 자식 테이블, er-modeling 규칙 3/5)
CREATE TABLE sitter_available_pet_types (
    id         UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    sitter_id  UUID        NOT NULL,
    pet_type   VARCHAR(50) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT fk_sitter_pet_types_sitter FOREIGN KEY (sitter_id) REFERENCES sitters (id) ON DELETE CASCADE,
    CONSTRAINT ux_sitter_pet_types        UNIQUE (sitter_id, pet_type)
);
COMMENT ON TABLE sitter_available_pet_types IS 'Sitter.availablePetTypes 배열의 3NF 분해';

-- Sitter.availableDates (array → 3NF)
CREATE TABLE sitter_available_dates (
    id             UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    sitter_id      UUID        NOT NULL,
    available_date DATE        NOT NULL,
    created_at     TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT fk_sitter_dates_sitter FOREIGN KEY (sitter_id) REFERENCES sitters (id) ON DELETE CASCADE,
    CONSTRAINT ux_sitter_dates        UNIQUE (sitter_id, available_date)
);
CREATE INDEX ix_sitter_dates_date ON sitter_available_dates (available_date);
COMMENT ON TABLE sitter_available_dates IS 'Sitter.availableDates 배열의 3NF 분해 — GET /sitters?date= 필터';

-- Sitter.careTypesOffered (array → 3NF)
CREATE TABLE sitter_care_types_offered (
    id              UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    sitter_id       UUID         NOT NULL,
    care_type_badge VARCHAR(100) NOT NULL,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT fk_sitter_badges_sitter FOREIGN KEY (sitter_id) REFERENCES sitters (id) ON DELETE CASCADE,
    CONSTRAINT ux_sitter_badges        UNIQUE (sitter_id, care_type_badge)
);
COMMENT ON TABLE sitter_care_types_offered IS 'Sitter.careTypesOffered 배열의 3NF 분해 — 이수한 돌봄 유형 뱃지';


-- =============================================================================
-- 돌봄 예약 컨텍스트 (CTX-02) — care-booking-service
-- =============================================================================

-- CareBooking (ENT-02 / AGG-02)
CREATE TABLE care_bookings (
    id              UUID          PRIMARY KEY DEFAULT gen_random_uuid(),
    owner_id        UUID          NOT NULL,
    sitter_id       UUID          NOT NULL,
    pet_id          UUID          NOT NULL,
    care_type       VARCHAR(20)   NOT NULL,
    start_date      DATE          NOT NULL,
    end_date        DATE          NOT NULL,
    start_time      TIME,
    end_time        TIME,
    requests        VARCHAR(500),
    status          VARCHAR(20)   NOT NULL,
    total_amount    NUMERIC(14,0),
    payment_status  VARCHAR(20),
    created_at      TIMESTAMPTZ   NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ   NOT NULL DEFAULT now(),
    deleted_at      TIMESTAMPTZ,
    created_by      UUID,
    updated_by      UUID,
    deleted_by      UUID,
    CONSTRAINT fk_care_bookings_owner  FOREIGN KEY (owner_id)  REFERENCES users (id),
    CONSTRAINT fk_care_bookings_sitter FOREIGN KEY (sitter_id) REFERENCES sitters (id),
    CONSTRAINT fk_care_bookings_pet    FOREIGN KEY (pet_id)    REFERENCES pets (id),
    CONSTRAINT ck_care_bookings_care_type CHECK (care_type IN ('BOARDING', 'VISITING')),
    CONSTRAINT ck_care_bookings_status    CHECK (status IN ('PENDING','ACCEPTED','REJECTED','COMPLETED','CANCELLED','DISPUTED')),
    CONSTRAINT ck_care_bookings_pay_status CHECK (payment_status IS NULL OR payment_status IN ('PENDING','COMPLETED','REFUNDED')),
    CONSTRAINT ck_care_bookings_amount    CHECK (total_amount IS NULL OR total_amount >= 0),
    -- 2_ddd AGG-02 불변식: startDate <= endDate
    CONSTRAINT ck_care_bookings_date_order CHECK (start_date <= end_date)
);
COMMENT ON TABLE  care_bookings IS '돌봄 예약 (ENT-02 / AGG-02)';
COMMENT ON COLUMN care_bookings.total_amount IS '총 돌봄 비용(원). 고정소수점 — db-common-conventions 규칙 6';
COMMENT ON COLUMN care_bookings.status IS '1_spack.md 채택 (_workspace/spec-conflicts.md 충돌 D)';

CREATE INDEX ix_care_bookings_owner_status  ON care_bookings (owner_id, status)  WHERE deleted_at IS NULL;
CREATE INDEX ix_care_bookings_sitter_status ON care_bookings (sitter_id, status) WHERE deleted_at IS NULL;
-- POL-14 시터 24시간 무응답 스캔
CREATE INDEX ix_care_bookings_pending_since ON care_bookings (created_at) WHERE deleted_at IS NULL AND status = 'PENDING';
CREATE TRIGGER tg_care_bookings_updated_at BEFORE UPDATE ON care_bookings FOR EACH ROW EXECUTE FUNCTION set_updated_at();


-- PreMeeting (ENT-11 / DENT-03)
CREATE TABLE pre_meetings (
    id              UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    care_booking_id UUID        NOT NULL,
    owner_id        UUID        NOT NULL,
    sitter_id       UUID        NOT NULL,
    scheduled_time  TIMESTAMPTZ NOT NULL,
    status          VARCHAR(20) NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at      TIMESTAMPTZ,
    created_by      UUID,
    updated_by      UUID,
    deleted_by      UUID,
    CONSTRAINT fk_pre_meetings_booking FOREIGN KEY (care_booking_id) REFERENCES care_bookings (id),
    CONSTRAINT fk_pre_meetings_owner   FOREIGN KEY (owner_id)        REFERENCES users (id),
    CONSTRAINT fk_pre_meetings_sitter  FOREIGN KEY (sitter_id)       REFERENCES sitters (id),
    CONSTRAINT ck_pre_meetings_status  CHECK (status IN ('PENDING','ACCEPTED','COMPLETED','CANCELLED'))
);
COMMENT ON TABLE pre_meetings IS '사전 미팅 예약 (ENT-11 / DENT-03)';

CREATE INDEX ix_pre_meetings_booking ON pre_meetings (care_booking_id) WHERE deleted_at IS NULL;
CREATE TRIGGER tg_pre_meetings_updated_at BEFORE UPDATE ON pre_meetings FOR EACH ROW EXECUTE FUNCTION set_updated_at();


-- RecurringCareBooking (ENT-12 / AGG-03)
CREATE TABLE recurring_care_bookings (
    id                 UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    owner_id           UUID         NOT NULL,
    sitter_id          UUID         NOT NULL,
    pet_id             UUID         NOT NULL,
    care_type          VARCHAR(20)  NOT NULL,
    start_time         TIME         NOT NULL,
    end_time           TIME         NOT NULL,
    start_date         DATE         NOT NULL,
    end_date           DATE,
    payment_method_id  VARCHAR(255) NOT NULL,
    status             VARCHAR(20)  NOT NULL,
    created_at         TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at         TIMESTAMPTZ  NOT NULL DEFAULT now(),
    deleted_at         TIMESTAMPTZ,
    created_by         UUID,
    updated_by         UUID,
    deleted_by         UUID,
    CONSTRAINT fk_recurring_owner  FOREIGN KEY (owner_id)  REFERENCES users (id),
    CONSTRAINT fk_recurring_sitter FOREIGN KEY (sitter_id) REFERENCES sitters (id),
    CONSTRAINT fk_recurring_pet    FOREIGN KEY (pet_id)    REFERENCES pets (id),
    CONSTRAINT ck_recurring_care_type CHECK (care_type IN ('BOARDING', 'VISITING')),
    CONSTRAINT ck_recurring_status    CHECK (status IN ('ACTIVE', 'PAUSED', 'CANCELLED')),
    CONSTRAINT ck_recurring_date_order CHECK (end_date IS NULL OR start_date <= end_date)
);
COMMENT ON TABLE  recurring_care_bookings IS '정기 돌봄 예약 (ENT-12 / AGG-03)';
COMMENT ON COLUMN recurring_care_bookings.payment_method_id IS 'POL-05 매주 자동 결제에 사용될 결제 수단';

CREATE INDEX ix_recurring_owner_status ON recurring_care_bookings (owner_id, status) WHERE deleted_at IS NULL;
CREATE TRIGGER tg_recurring_updated_at BEFORE UPDATE ON recurring_care_bookings FOR EACH ROW EXECUTE FUNCTION set_updated_at();


-- RecurringCareBooking.repeatDays (array → 3NF)
-- 2_ddd AGG-03 불변식 'repeatDays is not empty' 는 빈 컬렉션 검사이므로 DB 제약으로 표현 불가
-- → 애플리케이션 레이어(도메인 서비스)에서 강제.
CREATE TABLE recurring_care_booking_repeat_days (
    id                        UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    recurring_care_booking_id UUID        NOT NULL,
    day_of_week               VARCHAR(10) NOT NULL,
    created_at                TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT fk_repeat_days_recurring FOREIGN KEY (recurring_care_booking_id) REFERENCES recurring_care_bookings (id) ON DELETE CASCADE,
    CONSTRAINT ux_repeat_days           UNIQUE (recurring_care_booking_id, day_of_week),
    CONSTRAINT ck_repeat_days_dow       CHECK (day_of_week IN ('MONDAY','TUESDAY','WEDNESDAY','THURSDAY','FRIDAY','SATURDAY','SUNDAY'))
);
COMMENT ON TABLE recurring_care_booking_repeat_days IS 'RecurringCareBooking.repeatDays 배열의 3NF 분해';


-- RecurringCareBookingSession (ENT-13 / DENT-05)
CREATE TABLE recurring_care_booking_sessions (
    id                        UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    recurring_care_booking_id UUID         NOT NULL,
    scheduled_date            DATE         NOT NULL,
    sitter_id                 UUID         NOT NULL,
    status                    VARCHAR(20)  NOT NULL,
    skip_reason               VARCHAR(255),
    sitter_unavailable        BOOLEAN      NOT NULL DEFAULT false,
    created_at                TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at                TIMESTAMPTZ  NOT NULL DEFAULT now(),
    deleted_at                TIMESTAMPTZ,
    created_by                UUID,
    updated_by                UUID,
    deleted_by                UUID,
    CONSTRAINT fk_sessions_recurring FOREIGN KEY (recurring_care_booking_id) REFERENCES recurring_care_bookings (id),
    CONSTRAINT fk_sessions_sitter    FOREIGN KEY (sitter_id)                 REFERENCES sitters (id),
    CONSTRAINT ck_sessions_status    CHECK (status IN ('SCHEDULED','SKIPPED','COMPLETED','CANCELLED'))
);
COMMENT ON TABLE  recurring_care_booking_sessions IS '정기 돌봄 개별 회차 (ENT-13 / DENT-05)';
COMMENT ON COLUMN recurring_care_booking_sessions.sitter_unavailable IS '2_ddd DENT-05 속성 (충돌 E — 합집합)';

CREATE INDEX ix_sessions_recurring_date ON recurring_care_booking_sessions (recurring_care_booking_id, scheduled_date) WHERE deleted_at IS NULL;
CREATE TRIGGER tg_sessions_updated_at BEFORE UPDATE ON recurring_care_booking_sessions FOR EACH ROW EXECUTE FUNCTION set_updated_at();


-- =============================================================================
-- 돌봄 일정 컨텍스트 (CTX-03) — care-schedule-service
-- =============================================================================

-- CareSchedule (ENT-03 / AGG-04)
-- 2_ddd AGG-04 불변식 'scheduleDate >= now (for new schedules)' + POL-06 은
-- '신규 등록 시점'에만 성립하는 규칙(기존 행은 시간이 지나면 과거가 됨) → 애플리케이션 레이어에서 검증.
CREATE TABLE care_schedules (
    id                    UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    pet_id                UUID        NOT NULL,
    user_id               UUID        NOT NULL,
    type                  VARCHAR(20) NOT NULL,
    scheduled_date        DATE        NOT NULL,
    scheduled_time        TIME,
    notification_enabled  BOOLEAN     NOT NULL,
    is_recurring          BOOLEAN     NOT NULL,
    repeat_end_date       DATE,
    created_at            TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at            TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at            TIMESTAMPTZ,
    created_by            UUID,
    updated_by            UUID,
    deleted_by            UUID,
    CONSTRAINT fk_care_schedules_pet  FOREIGN KEY (pet_id)  REFERENCES pets (id),
    CONSTRAINT fk_care_schedules_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT ck_care_schedules_type CHECK (type IN ('VACCINATION','WALK','FEEDING','GROOMING','MEDICATION','ETC')),
    CONSTRAINT ck_care_schedules_repeat_end CHECK (repeat_end_date IS NULL OR repeat_end_date >= scheduled_date)
);
COMMENT ON TABLE  care_schedules IS '펫 건강/일상 돌봄 일정 (ENT-03 / AGG-04)';
COMMENT ON COLUMN care_schedules.scheduled_date IS '스펙 필드명 date — SQL 예약어 회피 (er-modeling 규칙 1)';

CREATE INDEX ix_care_schedules_pet        ON care_schedules (pet_id) WHERE deleted_at IS NULL;
CREATE INDEX ix_care_schedules_notify_scan ON care_schedules (scheduled_date, notification_enabled) WHERE deleted_at IS NULL;
CREATE TRIGGER tg_care_schedules_updated_at BEFORE UPDATE ON care_schedules FOR EACH ROW EXECUTE FUNCTION set_updated_at();


-- =============================================================================
-- 돌봄 진행 컨텍스트 (CTX-04) — care-progress-service
-- =============================================================================

-- DailyLog (ENT-05 / AGG-05)
CREATE TABLE daily_logs (
    id               UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    care_booking_id  UUID         NOT NULL,
    sitter_id        UUID         NOT NULL,
    pet_id           UUID         NOT NULL,
    memo             VARCHAR(500) NOT NULL,
    image_url        TEXT,
    log_time         TIMESTAMPTZ  NOT NULL,
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at       TIMESTAMPTZ  NOT NULL DEFAULT now(),
    deleted_at       TIMESTAMPTZ,
    created_by       UUID,
    updated_by       UUID,
    deleted_by       UUID,
    CONSTRAINT fk_daily_logs_booking FOREIGN KEY (care_booking_id) REFERENCES care_bookings (id),
    CONSTRAINT fk_daily_logs_sitter  FOREIGN KEY (sitter_id)       REFERENCES sitters (id),
    CONSTRAINT fk_daily_logs_pet     FOREIGN KEY (pet_id)          REFERENCES pets (id)
);
COMMENT ON TABLE daily_logs IS '돌봄일지 (ENT-05 / AGG-05). 2_ddd 불변식 logDate/careBookingId is not null → NOT NULL 로 강제';

CREATE INDEX ix_daily_logs_booking_time ON daily_logs (care_booking_id, log_time) WHERE deleted_at IS NULL;
CREATE TRIGGER tg_daily_logs_updated_at BEFORE UPDATE ON daily_logs FOR EACH ROW EXECUTE FUNCTION set_updated_at();


-- CheckinCheckoutRecord (ENT-04 / DENT-06)
CREATE TABLE checkin_checkout_records (
    id               UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    daily_log_id     UUID,
    care_booking_id  UUID        NOT NULL,
    sitter_id        UUID        NOT NULL,
    type             VARCHAR(10) NOT NULL,
    recorded_at      TIMESTAMPTZ NOT NULL,
    created_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at       TIMESTAMPTZ,
    created_by       UUID,
    updated_by       UUID,
    deleted_by       UUID,
    CONSTRAINT fk_checkin_daily_log FOREIGN KEY (daily_log_id)    REFERENCES daily_logs (id),
    CONSTRAINT fk_checkin_booking   FOREIGN KEY (care_booking_id) REFERENCES care_bookings (id),
    CONSTRAINT fk_checkin_sitter    FOREIGN KEY (sitter_id)       REFERENCES sitters (id),
    CONSTRAINT ck_checkin_type      CHECK (type IN ('CHECKIN', 'CHECKOUT'))
);
COMMENT ON TABLE  checkin_checkout_records IS '체크인/체크아웃 기록 (ENT-04 / DENT-06)';
COMMENT ON COLUMN checkin_checkout_records.daily_log_id IS '2_ddd DENT-06 속성 (충돌 E). 체크인이 일지보다 먼저 생길 수 있어 nullable';
COMMENT ON COLUMN checkin_checkout_records.recorded_at IS '스펙 필드명 timestamp — SQL 예약어 회피';

-- POL-08 체크인 없는 체크아웃 거부 검사
CREATE INDEX ix_checkin_booking_type ON checkin_checkout_records (care_booking_id, type) WHERE deleted_at IS NULL;
CREATE TRIGGER tg_checkin_updated_at BEFORE UPDATE ON checkin_checkout_records FOR EACH ROW EXECUTE FUNCTION set_updated_at();


-- DailySummary (ENT-06 / DENT-07)
CREATE TABLE daily_summaries (
    id                   UUID          PRIMARY KEY DEFAULT gen_random_uuid(),
    daily_log_id         UUID,
    care_booking_id      UUID          NOT NULL,
    owner_id             UUID          NOT NULL,
    sitter_id            UUID          NOT NULL,
    summary_date         DATE          NOT NULL,
    summary_text         VARCHAR(1000),
    meal_notes           VARCHAR(255),
    walk_notes           VARCHAR(255),
    poop_notes           VARCHAR(255),
    special_notes        VARCHAR(500),
    sent_at              TIMESTAMPTZ,
    scheduled_send_time  TIME          NOT NULL DEFAULT '20:00',
    created_at           TIMESTAMPTZ   NOT NULL DEFAULT now(),
    updated_at           TIMESTAMPTZ   NOT NULL DEFAULT now(),
    deleted_at           TIMESTAMPTZ,
    created_by           UUID,
    updated_by           UUID,
    deleted_by           UUID,
    CONSTRAINT fk_summaries_daily_log FOREIGN KEY (daily_log_id)    REFERENCES daily_logs (id),
    CONSTRAINT fk_summaries_booking   FOREIGN KEY (care_booking_id) REFERENCES care_bookings (id),
    CONSTRAINT fk_summaries_owner     FOREIGN KEY (owner_id)        REFERENCES users (id),
    CONSTRAINT fk_summaries_sitter    FOREIGN KEY (sitter_id)       REFERENCES sitters (id)
);
COMMENT ON TABLE  daily_summaries IS '일일 돌봄 요약 카드 (ENT-06 / DENT-07). 속성은 1_spack + 2_ddd 합집합 (충돌 E)';
COMMENT ON COLUMN daily_summaries.scheduled_send_time IS 'story_04_6 "저녁 8시 자동 발송" → 기본값 20:00. PATCH /carebookings/{id}/dailysummary/sendtime 으로 변경';

CREATE UNIQUE INDEX ux_summaries_booking_date ON daily_summaries (care_booking_id, summary_date) WHERE deleted_at IS NULL;
CREATE        INDEX ix_summaries_send_queue   ON daily_summaries (scheduled_send_time) WHERE deleted_at IS NULL AND sent_at IS NULL;
CREATE TRIGGER tg_summaries_updated_at BEFORE UPDATE ON daily_summaries FOR EACH ROW EXECUTE FUNCTION set_updated_at();


-- WalkRecord (ENT-20 / AGG-06)
CREATE TABLE walk_records (
    id               UUID          PRIMARY KEY DEFAULT gen_random_uuid(),
    care_booking_id  UUID          NOT NULL,
    sitter_id        UUID          NOT NULL,
    start_time       TIMESTAMPTZ   NOT NULL,
    end_time         TIMESTAMPTZ,
    distance         NUMERIC(8,3),
    map_image_url    TEXT,
    status           VARCHAR(20)   NOT NULL DEFAULT 'IN_PROGRESS',
    created_at       TIMESTAMPTZ   NOT NULL DEFAULT now(),
    updated_at       TIMESTAMPTZ   NOT NULL DEFAULT now(),
    deleted_at       TIMESTAMPTZ,
    created_by       UUID,
    updated_by       UUID,
    deleted_by       UUID,
    CONSTRAINT fk_walk_records_booking FOREIGN KEY (care_booking_id) REFERENCES care_bookings (id),
    CONSTRAINT fk_walk_records_sitter  FOREIGN KEY (sitter_id)       REFERENCES sitters (id),
    CONSTRAINT ck_walk_records_status  CHECK (status IN ('IN_PROGRESS', 'COMPLETED')),
    CONSTRAINT ck_walk_records_distance CHECK (distance IS NULL OR distance >= 0),
    -- 2_ddd AGG-06 불변식: startTime <= endTime
    CONSTRAINT ck_walk_records_time_order CHECK (end_time IS NULL OR start_time <= end_time)
);
COMMENT ON TABLE  walk_records IS '산책 경로 기록 (ENT-20 / AGG-06)';
COMMENT ON COLUMN walk_records.end_time IS '1_spack 은 필수(O)이나 walks/start 시점엔 값이 없음 → nullable (POL-13 과 정합)';
COMMENT ON COLUMN walk_records.status IS '2_ddd AGG-06 불변식 "pathPoints is not empty if status is COMPLETED" 가 status 를 전제 → 파생 컬럼';

CREATE INDEX ix_walk_records_booking ON walk_records (care_booking_id) WHERE deleted_at IS NULL;
CREATE TRIGGER tg_walk_records_updated_at BEFORE UPDATE ON walk_records FOR EACH ROW EXECUTE FUNCTION set_updated_at();


-- WalkPathPoint (ENT-19 / DENT-08) — append-only 고빈도 GPS 포인트
CREATE TABLE walk_path_points (
    id              UUID             PRIMARY KEY DEFAULT gen_random_uuid(),
    walk_record_id  UUID             NOT NULL,
    latitude        DOUBLE PRECISION NOT NULL,
    longitude       DOUBLE PRECISION NOT NULL,
    recorded_at     TIMESTAMPTZ      NOT NULL,
    created_at      TIMESTAMPTZ      NOT NULL DEFAULT now(),
    CONSTRAINT fk_walk_points_record FOREIGN KEY (walk_record_id) REFERENCES walk_records (id) ON DELETE CASCADE,
    CONSTRAINT ck_walk_points_lat    CHECK (latitude  BETWEEN -90  AND 90),
    CONSTRAINT ck_walk_points_lon    CHECK (longitude BETWEEN -180 AND 180)
);
COMMENT ON TABLE walk_path_points IS '산책 경로 GPS 좌표 (ENT-19 / DENT-08). Phase 9 에서 PostGIS geography 컬럼 도입 검토';

CREATE INDEX ix_walk_points_record_time ON walk_path_points (walk_record_id, recorded_at);


-- =============================================================================
-- 결제 정산 컨텍스트 (CTX-01) — payment-service
-- =============================================================================

-- Payment (ENT-09 / AGG-01)
CREATE TABLE payments (
    id               UUID          PRIMARY KEY DEFAULT gen_random_uuid(),
    care_booking_id  UUID          NOT NULL,
    payer_id         UUID          NOT NULL,
    payee_id         UUID          NOT NULL,
    amount           NUMERIC(14,0) NOT NULL,
    currency         VARCHAR(3)    NOT NULL DEFAULT 'KRW',
    method           VARCHAR(20)   NOT NULL,
    status           VARCHAR(20)   NOT NULL,
    transaction_id   VARCHAR(255),
    paid_at          TIMESTAMPTZ,
    created_at       TIMESTAMPTZ   NOT NULL DEFAULT now(),
    updated_at       TIMESTAMPTZ   NOT NULL DEFAULT now(),
    deleted_at       TIMESTAMPTZ,
    created_by       UUID,
    updated_by       UUID,
    deleted_by       UUID,
    CONSTRAINT fk_payments_booking FOREIGN KEY (care_booking_id) REFERENCES care_bookings (id),
    CONSTRAINT fk_payments_payer   FOREIGN KEY (payer_id)        REFERENCES users (id),
    CONSTRAINT fk_payments_payee   FOREIGN KEY (payee_id)        REFERENCES users (id),
    -- 2_ddd AGG-01 불변식: amount > 0
    CONSTRAINT ck_payments_amount   CHECK (amount > 0),
    CONSTRAINT ck_payments_currency CHECK (currency = 'KRW'),
    CONSTRAINT ck_payments_method   CHECK (method IN ('CREDIT_CARD','BANK_TRANSFER','KAKAO_PAY','NAVER_PAY')),
    CONSTRAINT ck_payments_status   CHECK (status IN ('PENDING','COMPLETED','FAILED','REFUNDED'))
);
COMMENT ON TABLE  payments IS '돌봄 서비스 결제 (ENT-09 / AGG-01)';
COMMENT ON COLUMN payments.amount IS '결제 금액(원). 고정소수점 NUMERIC — 부동소수점 금지 (db-common-conventions 규칙 6)';
COMMENT ON COLUMN payments.transaction_id IS '외부 Payment Gateway 거래 ID (SVC-03 External Dependency)';

CREATE INDEX ix_payments_booking ON payments (care_booking_id) WHERE deleted_at IS NULL;
CREATE INDEX ix_payments_payer   ON payments (payer_id)        WHERE deleted_at IS NULL;
CREATE TRIGGER tg_payments_updated_at BEFORE UPDATE ON payments FOR EACH ROW EXECUTE FUNCTION set_updated_at();


-- Refund (ENT-14 / DENT-01)
CREATE TABLE refunds (
    id               UUID          PRIMARY KEY DEFAULT gen_random_uuid(),
    payment_id       UUID          NOT NULL,
    care_booking_id  UUID          NOT NULL,
    amount           NUMERIC(14,0) NOT NULL,
    reason           VARCHAR(255),
    refund_policy    VARCHAR(50),
    refunded_at      TIMESTAMPTZ,
    status           VARCHAR(20)   NOT NULL,
    created_at       TIMESTAMPTZ   NOT NULL DEFAULT now(),
    updated_at       TIMESTAMPTZ   NOT NULL DEFAULT now(),
    deleted_at       TIMESTAMPTZ,
    created_by       UUID,
    updated_by       UUID,
    deleted_by       UUID,
    CONSTRAINT fk_refunds_payment FOREIGN KEY (payment_id)      REFERENCES payments (id),
    CONSTRAINT fk_refunds_booking FOREIGN KEY (care_booking_id) REFERENCES care_bookings (id),
    CONSTRAINT ck_refunds_amount  CHECK (amount >= 0),
    CONSTRAINT ck_refunds_status  CHECK (status IN ('PENDING','COMPLETED','FAILED'))
);
COMMENT ON TABLE  refunds IS '환불 (ENT-14 / DENT-01)';
COMMENT ON COLUMN refunds.refund_policy IS '2_ddd DENT-01 속성 (충돌 E). POL-02/03/04 중 적용된 환불 정책 기록';
COMMENT ON COLUMN refunds.refunded_at IS '1_spack 은 필수(O)이나 status=PENDING 시점엔 미정 → nullable';

CREATE INDEX ix_refunds_payment ON refunds (payment_id) WHERE deleted_at IS NULL;
CREATE TRIGGER tg_refunds_updated_at BEFORE UPDATE ON refunds FOR EACH ROW EXECUTE FUNCTION set_updated_at();


-- Settlement (ENT-16 / DENT-02)
CREATE TABLE settlements (
    id               UUID          PRIMARY KEY DEFAULT gen_random_uuid(),
    payment_id       UUID          NOT NULL,
    sitter_id        UUID          NOT NULL,
    amount           NUMERIC(14,0) NOT NULL,
    settlement_date  DATE          NOT NULL,
    paid_at          TIMESTAMPTZ,
    status           VARCHAR(20)   NOT NULL,
    created_at       TIMESTAMPTZ   NOT NULL DEFAULT now(),
    updated_at       TIMESTAMPTZ   NOT NULL DEFAULT now(),
    deleted_at       TIMESTAMPTZ,
    created_by       UUID,
    updated_by       UUID,
    deleted_by       UUID,
    CONSTRAINT fk_settlements_payment FOREIGN KEY (payment_id) REFERENCES payments (id),
    CONSTRAINT fk_settlements_sitter  FOREIGN KEY (sitter_id)  REFERENCES sitters (id),
    CONSTRAINT ck_settlements_amount  CHECK (amount > 0),
    CONSTRAINT ck_settlements_status  CHECK (status IN ('PENDING','COMPLETED','FAILED','WITHHELD'))
);
COMMENT ON TABLE  settlements IS '시터 정산 (ENT-16 / DENT-02)';
COMMENT ON COLUMN settlements.status IS 'WITHHELD 는 2_ddd DENT-02 에서 유래 (충돌 E) — POL-12 분쟁 시 정산 보류에 필수';

CREATE INDEX ix_settlements_sitter_status ON settlements (sitter_id, status) WHERE deleted_at IS NULL;
CREATE INDEX ix_settlements_payment       ON settlements (payment_id)        WHERE deleted_at IS NULL;
CREATE TRIGGER tg_settlements_updated_at BEFORE UPDATE ON settlements FOR EACH ROW EXECUTE FUNCTION set_updated_at();


-- =============================================================================
-- 후기 — sitter-service (3_architecture SVC-09 owned_aggregates=[Review, Sitter])
-- =============================================================================

-- Review (ENT-15 / DENT-04)
CREATE TABLE reviews (
    id               UUID           PRIMARY KEY DEFAULT gen_random_uuid(),
    care_booking_id  UUID           NOT NULL,
    sitter_id        UUID           NOT NULL,
    reviewer_id      UUID           NOT NULL,
    rating           SMALLINT       NOT NULL,
    comment          VARCHAR(1000),
    created_at       TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at       TIMESTAMPTZ    NOT NULL DEFAULT now(),
    deleted_at       TIMESTAMPTZ,
    created_by       UUID,
    updated_by       UUID,
    deleted_by       UUID,
    CONSTRAINT fk_reviews_booking  FOREIGN KEY (care_booking_id) REFERENCES care_bookings (id),
    CONSTRAINT fk_reviews_sitter   FOREIGN KEY (sitter_id)       REFERENCES sitters (id),
    CONSTRAINT fk_reviews_reviewer FOREIGN KEY (reviewer_id)     REFERENCES users (id),
    CONSTRAINT ck_reviews_rating   CHECK (rating BETWEEN 1 AND 5)
);
COMMENT ON TABLE reviews IS '시터 후기 (ENT-15 / DENT-04). 소유 서비스는 3_architecture SVC-09 기준';

CREATE UNIQUE INDEX ux_reviews_booking_reviewer ON reviews (care_booking_id, reviewer_id) WHERE deleted_at IS NULL;
CREATE        INDEX ix_reviews_sitter           ON reviews (sitter_id)                    WHERE deleted_at IS NULL;
CREATE TRIGGER tg_reviews_updated_at BEFORE UPDATE ON reviews FOR EACH ROW EXECUTE FUNCTION set_updated_at();


-- =============================================================================
-- 분쟁 관리 컨텍스트 (CTX-05) — dispute-service
-- =============================================================================

-- Dispute (ENT-07 / AGG-07)
CREATE TABLE disputes (
    id                  UUID           PRIMARY KEY DEFAULT gen_random_uuid(),
    care_booking_id     UUID           NOT NULL,
    reporter_id         UUID           NOT NULL,
    description         VARCHAR(1000)  NOT NULL,
    status              VARCHAR(20)    NOT NULL,
    filed_at            TIMESTAMPTZ    NOT NULL,
    resolved_at         TIMESTAMPTZ,
    resolution_details  VARCHAR(1000),
    created_at          TIMESTAMPTZ    NOT NULL DEFAULT now(),
    updated_at          TIMESTAMPTZ    NOT NULL DEFAULT now(),
    deleted_at          TIMESTAMPTZ,
    created_by          UUID,
    updated_by          UUID,
    deleted_by          UUID,
    CONSTRAINT fk_disputes_booking  FOREIGN KEY (care_booking_id) REFERENCES care_bookings (id),
    CONSTRAINT fk_disputes_reporter FOREIGN KEY (reporter_id)     REFERENCES users (id),
    CONSTRAINT ck_disputes_status   CHECK (status IN ('OPEN','IN_PROGRESS','RESOLVED'))
);
COMMENT ON TABLE  disputes IS '분쟁 접수 (ENT-07 / AGG-07). 2_ddd 불변식 careBookingId is not null → NOT NULL';
COMMENT ON COLUMN disputes.status IS '1_spack.md 채택 (_workspace/spec-conflicts.md 충돌 D)';

-- POL-12 분쟁 건 정산 보류 조회
CREATE INDEX ix_disputes_booking ON disputes (care_booking_id) WHERE deleted_at IS NULL;
CREATE INDEX ix_disputes_status  ON disputes (status)          WHERE deleted_at IS NULL;
CREATE TRIGGER tg_disputes_updated_at BEFORE UPDATE ON disputes FOR EACH ROW EXECUTE FUNCTION set_updated_at();


-- =============================================================================
-- 알림 컨텍스트 (CTX-08) — notification-worker
-- =============================================================================

-- Notification (ENT-08 / AGG-11)
CREATE TABLE notifications (
    id           UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id      UUID         NOT NULL,
    type         VARCHAR(30)  NOT NULL,
    message      VARCHAR(500) NOT NULL,
    is_read      BOOLEAN      NOT NULL DEFAULT false,
    status       VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
    created_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at   TIMESTAMPTZ  NOT NULL DEFAULT now(),
    deleted_at   TIMESTAMPTZ,
    created_by   UUID,
    updated_by   UUID,
    deleted_by   UUID,
    CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT ck_notifications_type CHECK (type IN (
        'CARE_SCHEDULE','BOOKING_REQUEST','BOOKING_ACCEPTED','DAILY_LOG',
        'SITTER_RESPONSE_REMINDER','SITTER_APPROVED','PRE_MEETING','RECURRING_SKIP','REFUND')),
    CONSTRAINT ck_notifications_status CHECK (status IN ('PENDING','SENT','FAILED','READ')),
    -- 2_ddd AGG-11 불변식: message is not empty
    CONSTRAINT ck_notifications_message_not_empty CHECK (length(trim(message)) > 0)
);
COMMENT ON TABLE  notifications IS '알림 (ENT-08 / AGG-11). 2_ddd 불변식 recipientId is not null → user_id NOT NULL';
COMMENT ON COLUMN notifications.status IS '2_ddd AGG-11 불변식이 요구하는 상태 — 1_spack 엔티티엔 없어 추가';

CREATE INDEX ix_notifications_user_unread ON notifications (user_id, is_read) WHERE deleted_at IS NULL;
CREATE INDEX ix_notifications_send_queue  ON notifications (created_at) WHERE deleted_at IS NULL AND status = 'PENDING';
CREATE TRIGGER tg_notifications_updated_at BEFORE UPDATE ON notifications FOR EACH ROW EXECUTE FUNCTION set_updated_at();
