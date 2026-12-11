package com.hotelhub.state;

import com.hotelhub.exception.InvalidStateTransitionException;
import com.hotelhub.model.Booking;
import com.hotelhub.pricing.PricingService;
import com.hotelhub.pricing.RefundPolicy;
import com.hotelhub.value.Money;

import java.time.LocalDate;

public abstract class AbstractBookingState implements BookingState {
    protected InvalidStateTransitionException reject(String action) {
        return new InvalidStateTransitionException(
                "Cannot " + action + " when booking is in state " + getStatus());
    }

    @Override
    public void pay(Booking booking) {
        throw reject("pay");
    }

    @Override
    public void checkIn(Booking booking, LocalDate today) {
        throw reject("check in");
    }

    @Override
    public void checkOut(Booking booking) {
        throw reject("check out");
    }

    @Override
    public Money cancel(Booking booking, RefundPolicy policy, LocalDate today) {
        throw reject("cancel");
    }

    @Override
    public void markNoShow(Booking booking, LocalDate today) {
        throw reject("mark no-show");
    }
}