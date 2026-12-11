package com.hotelhub.notification;

import com.hotelhub.model.Booking;

public class SmsNotificationListener implements BookingListener {
    private final SmsSender smsSender;

    public SmsNotificationListener(SmsSender smsSender) {
        this.smsSender = smsSender;
    }

    @Override
    public void onEvent(BookingEvent event) {
        Booking b = event.getBooking();
        if (!b.getGuest().hasPhone()) {
            return;
        }
        String phone = b.getGuest().getPhone().get();
        String text = "HotelHub: Booking #" + b.getId() + " status is " + event.getType();
        smsSender.send(phone, text);
    }
}