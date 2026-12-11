package com.hotelhub.command;

import com.hotelhub.model.Booking;
import com.hotelhub.model.BookingBuilder;
import com.hotelhub.service.BookingService;

public class CreateBookingCommand implements Command {
    private final BookingService service;
    private final BookingBuilder builder;
    private int createdBookingId;

    public CreateBookingCommand(BookingService service, BookingBuilder builder) {
        this.service = service;
        this.builder = builder;
    }

    public int getCreatedBookingId() {
        return createdBookingId;
    }

    @Override
    public void execute() {
        Booking created = service.createBooking(builder);
        this.createdBookingId = created.getId();
    }

    @Override
    public void undo() {
        service.undoCreate(createdBookingId);
    }

    @Override
    public String describe() {
        return "Create booking #" + createdBookingId;
    }
}