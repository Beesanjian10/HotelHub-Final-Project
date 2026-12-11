package com.hotelhub.state;

import com.hotelhub.model.BookingStatus;

public class NoShowState extends AbstractBookingState {
    @Override
    public BookingStatus getStatus() {
        return BookingStatus.NO_SHOW;
    }
}