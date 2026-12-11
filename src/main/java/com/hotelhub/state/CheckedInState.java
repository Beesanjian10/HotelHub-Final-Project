package com.hotelhub.state;

import com.hotelhub.model.Booking;
import com.hotelhub.model.BookingStatus;

public class CheckedInState extends AbstractBookingState {
    @Override
    public BookingStatus getStatus() {
        return BookingStatus.CHECKED_IN;
    }

    @Override
    public void checkOut(Booking booking) {
        booking.getRoom().markDirty();
        booking.setState(new CheckedOutState());
    }
}