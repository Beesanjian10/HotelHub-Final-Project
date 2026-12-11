package com.hotelhub.command;

import com.hotelhub.service.BookingService;
import com.hotelhub.value.Money;

public class CancelBookingCommand implements Command {
    private final BookingService service;
    private final int bookingId;
    private Money refund = Money.zero();

    public CancelBookingCommand(BookingService service, int bookingId) {
        this.service = service;
        this.bookingId = bookingId;
    }

    public Money getRefund() {
        return refund;
    }

    @Override
    public void execute() {
        this.refund = service.cancel(bookingId);
    }

    @Override
    public void undo() {
        service.undoCancel(bookingId);
    }

    @Override
    public String describe() {
        return "Cancel booking #" + bookingId + " (refund: " + refund + ")";
    }
}