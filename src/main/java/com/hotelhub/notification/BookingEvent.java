package com.hotelhub.notification;

import com.hotelhub.model.Booking;
import java.time.LocalDateTime;

public final class BookingEvent {
    private final Booking booking;
    private final BookingEventType type;
    private final LocalDateTime timestamp;

    public BookingEvent(Booking booking, BookingEventType type, LocalDateTime timestamp) {
        this.booking = booking;
        this.type = type;
        this.timestamp = timestamp;
    }

    public Booking getBooking() {
        return booking;
    }

    public BookingEventType getType() {
        return type;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String describe() {
        return "[" + timestamp + "] Booking #" + booking.getId()
                + " (" + booking.getGuest().getName() + ", Room " + booking.getRoom().getNumber()
                + ") -> " + type;
    }
}