package com.hotelhub.state;

import com.hotelhub.model.BookingStatus;

public class CancelledState extends AbstractBookingState {
    @Override
    public BookingStatus getStatus() {
        return BookingStatus.CANCELLED;
    }
}