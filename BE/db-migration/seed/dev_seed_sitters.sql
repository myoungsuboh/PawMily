-- =============================================================================
-- dev_seed_sitters.sql — Phase 4 검증용 시터 테스트 데이터
--
-- ⚠️ Flyway 마이그레이션이 아니다 (migrations/ 밖에 있음). 개발/검증용 시드 전용.
-- 시터 등록 API 는 Phase 5 이므로, Phase 4 의 검색/프로필 조회를 검증하려면 데이터가 필요하다
-- (00-ORCHESTRATOR Verify 4: "테스트용 시터 데이터를 시드하고, FE를 통해 시터를 검색").
--
-- 멱등: 고정 UUID + ON CONFLICT (id) DO NOTHING. 여러 번 실행해도 안전하다.
-- 대상은 localhost 의 개발 DB 여야 한다.
-- =============================================================================

-- ── 사용자 (FK 근원) ──
INSERT INTO users (id, email, social_provider, social_id, role) VALUES
  ('11111111-1111-1111-1111-111111111111', 'seed-owner@petcare.local',  'GOOGLE', 'seed-owner',  'pet_owner'),
  ('22222222-2222-2222-2222-222222222221', 'seed-sitter1@petcare.local','KAKAO',  'seed-sitter1','pet_sitter'),
  ('22222222-2222-2222-2222-222222222222', 'seed-sitter2@petcare.local','KAKAO',  'seed-sitter2','pet_sitter')
ON CONFLICT (id) DO NOTHING;

-- ── 시터 (둘 다 APPROVED — 검색은 APPROVED 만 노출) ──
INSERT INTO sitters (id, user_id, name, experience, care_style, location, status) VALUES
  ('33333333-3333-3333-3333-333333333331', '22222222-2222-2222-2222-222222222221',
   '김시터', '5년', '친화적이고 꼼꼼하게 돌봐요', '서울 강남구', 'APPROVED'),
  ('33333333-3333-3333-3333-333333333332', '22222222-2222-2222-2222-222222222222',
   '박시터', '2년', '활발한 산책 위주', '부산 해운대구', 'APPROVED')
ON CONFLICT (id) DO NOTHING;

-- ── 시터1 자식 데이터 (강아지·고양이 / 2026-08-01 가용 / 방문 돌봄 뱃지) ──
INSERT INTO sitter_available_pet_types (id, sitter_id, pet_type) VALUES
  ('a1111111-0000-0000-0000-000000000001', '33333333-3333-3333-3333-333333333331', '강아지'),
  ('a1111111-0000-0000-0000-000000000002', '33333333-3333-3333-3333-333333333331', '고양이'),
  ('a2222222-0000-0000-0000-000000000001', '33333333-3333-3333-3333-333333333332', '강아지')
ON CONFLICT (id) DO NOTHING;

INSERT INTO sitter_available_dates (id, sitter_id, available_date) VALUES
  ('b1111111-0000-0000-0000-000000000001', '33333333-3333-3333-3333-333333333331', DATE '2026-08-01'),
  ('b1111111-0000-0000-0000-000000000002', '33333333-3333-3333-3333-333333333331', DATE '2026-08-02'),
  ('b2222222-0000-0000-0000-000000000001', '33333333-3333-3333-3333-333333333332', DATE '2026-08-01')
ON CONFLICT (id) DO NOTHING;

INSERT INTO sitter_care_types_offered (id, sitter_id, care_type_badge) VALUES
  ('c1111111-0000-0000-0000-000000000001', '33333333-3333-3333-3333-333333333331', '고양이 방문 돌봄 전문가'),
  ('c1111111-0000-0000-0000-000000000002', '33333333-3333-3333-3333-333333333331', '대형견 가능'),
  ('c2222222-0000-0000-0000-000000000001', '33333333-3333-3333-3333-333333333332', '위탁 돌봄')
ON CONFLICT (id) DO NOTHING;

-- ── 후기용 FK 체인: 펫 → 돌봄 예약 → 후기 ──
INSERT INTO pets (id, owner_id, name, species, birth_date, gender, neutered) VALUES
  ('44444444-4444-4444-4444-444444444441', '11111111-1111-1111-1111-111111111111',
   '시드멍', '강아지', DATE '2021-05-05', 'MALE', true)
ON CONFLICT (id) DO NOTHING;

INSERT INTO care_bookings
  (id, owner_id, sitter_id, pet_id, care_type, start_date, end_date, status) VALUES
  ('55555555-5555-5555-5555-555555555551', '11111111-1111-1111-1111-111111111111',
   '33333333-3333-3333-3333-333333333331', '44444444-4444-4444-4444-444444444441',
   'VISITING', DATE '2026-07-01', DATE '2026-07-02', 'COMPLETED')
ON CONFLICT (id) DO NOTHING;

INSERT INTO reviews (id, care_booking_id, sitter_id, reviewer_id, rating, comment) VALUES
  ('66666666-6666-6666-6666-666666666661', '55555555-5555-5555-5555-555555555551',
   '33333333-3333-3333-3333-333333333331', '11111111-1111-1111-1111-111111111111',
   5, '우리 아이를 정말 잘 돌봐주셨어요. 사진도 자주 보내주시고 최고예요!')
ON CONFLICT (id) DO NOTHING;
