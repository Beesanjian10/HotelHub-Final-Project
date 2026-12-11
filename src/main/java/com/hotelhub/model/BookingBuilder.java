package com.hotelhub.model;

import com.hotelhub.exception.InvalidBookingException;
import com.hotelhub.pricing.ExtraType;
import com.hotelhub.value.DateRange;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;

public class BookingBuilder {
    int id;
    Guest guest;
    Room room;
    LocalDate checkIn;
    LocalDate checkOut;
    final Set<ExtraType> extras = new LinkedHashSet<>();
    String specialRequests = "";

    public BookingBuilder id(int id) {
        this.id = id;
        return this;
    }

    public BookingBuilder guest(Guest guest) {
        this.guest = guest;
        return this;
    }

    public BookingBuilder room(Room room) {
        this.room = room;
        return this;
    }

    public BookingBuilder dates(LocalDate checkIn, LocalDate checkOut) {
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        return this;
    }

    public BookingBuilder withExtra(ExtraType extra) {
        if (extra != null) {
            this.extras.add(extra);
        }
        return this;
    }

    public BookingBuilder specialRequests(String text) {
        this.specialRequests = text != null ? text : "";
        return this;
    }

    public Booking build() {
        if (guest == null) {
            throw new InvalidBookingException("Guest is required.");
        }
        if (room == null) {
            throw new InvalidBookingException("Room is required.");
        }
        new DateRange(checkIn, checkOut); // validates checkIn and checkOut
        return new Booking(this);
    }
}