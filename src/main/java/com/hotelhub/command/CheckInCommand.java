package com.hotelhub.command;

import com.hotelhub.service.BookingService;

public class CheckInCommand implements Command {
    private final BookingService service;
    private final int bookingId;

    public CheckInCommand(BookingService service, int bookingId) {
        this.service = service;
        this.bookingId = bookingId;
    }

    @Override
    public void execute() {
        service.checkIn(bookingId);
    }

    @Override
    public void undo() {
        service.undoCheckIn(bookingId);
    }

    @Override
    public String describe() {
        return "Check in booking #" + bookingId;
    }
}