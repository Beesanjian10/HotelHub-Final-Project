package com.hotelhub.notification;

import com.hotelhub.service.HousekeepingService;

public class HousekeepingListener implements BookingListener {
    private final HousekeepingService housekeeping;

    public HousekeepingListener(HousekeepingService housekeeping) {
        this.housekeeping = housekeeping;
    }

    @Override
    public void onEvent(BookingEvent event) {
        if (event.getType() == BookingEventType.CHECKED_OUT) {
            housekeeping.createTask(event.getBooking().getRoom(), event.getBooking().getId());
        }
    }
}