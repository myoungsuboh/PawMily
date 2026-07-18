package com.petcare.carebooking.dto;

import com.petcare.carebooking.domain.BookingStatus;
import com.petcare.carebooking.domain.CareBooking;
import java.util.UUID;

/**
 * 돌봄 예약 상태 응답 — POST /carebookings (201) 및 PATCH .../accept (200) 공용.
 *
 * <p>1_spack.md: {@code {bookingId, status}}
 */
public record BookingStatusResponse(UUID bookingId, BookingStatus status) {

    public static BookingStatusResponse from(CareBooking b) {
        return new BookingStatusResponse(b.getId(), b.getStatus());
    }
}
