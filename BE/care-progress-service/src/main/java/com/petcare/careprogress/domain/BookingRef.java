package com.petcare.careprogress.domain;

import java.util.UUID;

/**
 * 돌봄 예약의 읽기 전용 참조 모델 (care_bookings 의 일부).
 *
 * <p>돌봄 진행 서비스는 CareBooking 애그리거트를 소유하지 않지만, 소유권 검사(시터/보호자)와
 * 파생값(petId)을 위해 예약을 읽어야 한다. 서비스 간 직접 호출 경로가 없어 공유 DB 를 직접
 * 조회한다 (_workspace/spec-conflicts.md 충돌 J).
 *
 * @param ownerId  예약의 보호자 id (users.id) — GET .../walks 는 보호자도 조회 가능
 * @param sitterId 예약의 시터 id (sitters.id, users.id 아님 — 충돌 Q)
 * @param petId    예약의 펫 id
 */
public record BookingRef(UUID ownerId, UUID sitterId, UUID petId) {
}
