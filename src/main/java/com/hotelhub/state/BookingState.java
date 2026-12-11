package com.hotelhub.state;

import com.hotelhub.model.Booking;
import com.hotelhub.model.BookingStatus;
import com.hotelhub.pricing.PricingService;
import com.hotelhub.pricing.RefundPolicy;
import com.hotelhub.value.Money;

import java.time.LocalDate;

public interface BookingState {
    BookingStatus getStatus();
    void pay(Booking booking);
    void checkIn(Booking booking, LocalDate today);
    void checkOut(Booking booking);
    Money cancel(Booking booking, RefundPolicy policy, LocalDate today);
    void markNoShow(Booking booking, LocalDate today);
}