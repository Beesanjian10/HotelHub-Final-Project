package com.hotelhub.pricing;

import com.hotelhub.model.Booking;
import com.hotelhub.value.Money;

import java.time.LocalDate;

public interface RefundPolicy {
    Money calculateRefund(Booking booking, LocalDate today);
}