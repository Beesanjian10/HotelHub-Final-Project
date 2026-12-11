package com.hotelhub.notification;

import com.hotelhub.model.Booking;

public class EmailNotificationListener implements BookingListener {
    private final EmailSender emailSender;

    public EmailNotificationListener(EmailSender emailSender) {
        this.emailSender = emailSender;
    }

    @Override
    public void onEvent(BookingEvent event) {
        Booking b = event.getBooking();
        String to = b.getGuest().getEmail().getValue();
        String subject = "HotelHub Booking #" + b.getId() + " - " + event.getType();
        String body = "Dear " + b.getGuest().getName()
                + ", your booking for room " + b.getRoom().getNumber()
                + " is now " + event.getType() + ".";
        emailSender.send(to, subject, body);
    }
}