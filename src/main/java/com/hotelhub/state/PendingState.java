package com.hotelhub.state;

import com.hotelhub.model.Booking;
import com.hotelhub.model.BookingStatus;
import com.hotelhub.pricing.PricingService;
import com.hotelhub.pricing.RefundPolicy;
import com.hotelhub.value.Money;

import java.time.LocalDate;

public class PendingState extends AbstractBookingState {
    @Override
    public BookingStatus getStatus() {
        return BookingStatus.PENDING;
    }

    @Override
    public void pay(Booking booking) {
        booking.setState(new ConfirmedState());
    }

    @Override
    public Money cancel(Booking booking, RefundPolicy policy, LocalDate today) {
        booking.setState(new CancelledState());
        return Money.zero();
    }
}