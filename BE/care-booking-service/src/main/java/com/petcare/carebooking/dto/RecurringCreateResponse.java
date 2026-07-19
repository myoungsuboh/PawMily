package com.petcare.carebooking.dto;

import com.petcare.carebooking.domain.RecurringCareBooking;
import com.petcare.carebooking.domain.RecurringStatus;
import java.util.UUID;

/**
 * POST /api/v1/recurring-carebookings 응답 (201): {@code {recurringBookingId, status}}.
 */
public record RecurringCreateResponse(UUID recurringBookingId, RecurringStatus status) {

    public static RecurringCreateResponse from(RecurringCareBooking r) {
        return new RecurringCreateResponse(r.getId(), r.getStatus());
    }
}
