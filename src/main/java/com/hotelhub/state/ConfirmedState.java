package com.hotelhub.state;

import com.hotelhub.exception.InvalidBookingException;
import com.hotelhub.model.Booking;
import com.hotelhub.model.BookingStatus;
import com.hotelhub.pricing.PricingService;
import com.hotelhub.pricing.RefundPolicy;
import com.hotelhub.value.Money;

import java.time.LocalDate;

public class ConfirmedState extends AbstractBookingState {
    @Override
    public BookingStatus getStatus() {
        return BookingStatus.CONFIRMED;
    }

    @Override
    public void checkIn(Booking booking, LocalDate today) {
        LocalDate checkInDate = booking.getDateRange().getCheckIn();
        if (!today.isEqual(checkInDate)) {
            throw new InvalidBookingException(
                    "Check-in is only allowed on the check-in date (" + checkInDate + "), today is " + today);
        }
        booking.getRoom().ensureReadyForCheckIn();
        booking.getRoom().markOccupied();
        booking.setState(new CheckedInState());
    }

    @Override
    public Money cancel(Booking booking, RefundPolicy policy, LocalDate today) {
        Money refund = policy.calculateRefund(booking, today);
        booking.setState(new CancelledState());
        return refund;
    }

    @Override
    public void markNoShow(Booking booking, LocalDate today) {
        LocalDate checkInDate = booking.getDateRange().getCheckIn();
        if (today.isBefore(checkInDate)) {
            throw new InvalidBookingException("Cannot mark no-show before check-in date (" + checkInDate + ")");
        }
        booking.setState(new NoShowState());
    }
}