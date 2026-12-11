package com.hotelhub.state;

import com.hotelhub.model.BookingStatus;

public class CheckedOutState extends AbstractBookingState {
    @Override
    public BookingStatus getStatus() {
        return BookingStatus.CHECKED_OUT;
    }
}