package com.petcare.careprogress.domain;

import java.util.UUID;

/**
 * 돌봄 예약의 읽기 전용 참조 모델 (care_bookings 의 일부).
 *
 * <p>돌봄 진행 서비스는 CareBooking 애그리거트를 소유하지 않지만, 일지 작성 시 소유권(시터)과
 * petId 를 얻으려면 예약을 읽어야 한다. 서비스 간 직접 호출 경로가 없어 공유 DB 를 직접 조회한다
 * (_workspace/spec-conflicts.md 충돌 J).
 *
 * @param sitterId 예약의 시터 id (sitters.id)
 * @param petId    예약의 펫 id
 */
public record BookingRef(UUID sitterId, UUID petId) {
}
