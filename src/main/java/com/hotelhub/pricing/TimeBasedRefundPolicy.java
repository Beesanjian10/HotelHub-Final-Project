package com.hotelhub.pricing;

import com.hotelhub.model.Booking;
import com.hotelhub.value.Money;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class TimeBasedRefundPolicy implements RefundPolicy {
    @Override
    public Money calculateRefund(Booking booking, LocalDate today) {
        long daysUntilCheckIn = ChronoUnit.DAYS.between(today, booking.getDateRange().getCheckIn());
        Money total = booking.getTotalPrice();

        if (daysUntilCheckIn >= 7) {
            return total.rounded();
        } else if (daysUntilCheckIn >= 2) {
            return total.multiply(new BigDecimal("0.50")).rounded();
        } else {
            return Money.zero().rounded();
        }
    }
}