package com.hotelhub.pricing;

import com.hotelhub.model.Booking;
import com.hotelhub.value.Money;

import java.time.LocalDate;

public class MembershipRefundPolicy implements RefundPolicy {
    private final RefundPolicy fallback;

    public MembershipRefundPolicy(RefundPolicy fallback) {
        this.fallback = fallback;
    }

    @Override
    public Money calculateRefund(Booking booking, LocalDate today) {
        if (booking.getGuest().getMembership().hasFullRefundGuarantee()) {
            return booking.getTotalPrice().rounded();
        }
        return fallback.calculateRefund(booking, today);
    }
}