package com.hotelhub.command;

import com.hotelhub.service.BookingService;
import com.hotelhub.service.HousekeepingService;

public class CheckOutCommand implements Command {
    private final BookingService bookingService;
    private final HousekeepingService housekeepingService;
    private final int bookingId;

    public CheckOutCommand(BookingService bookingService, HousekeepingService housekeepingService, int bookingId) {
        this.bookingService = bookingService;
        this.housekeepingService = housekeepingService;
        this.bookingId = bookingId;
    }

    @Override
    public void execute() {
        bookingService.checkOut(bookingId);
    }

    @Override
    public void undo() {
        bookingService.undoCheckOut(bookingId);
        housekeepingService.removeTaskForBooking(bookingId);
    }

    @Override
    public String describe() {
        return "Check out booking #" + bookingId;
    }
}