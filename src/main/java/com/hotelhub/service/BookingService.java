package com.hotelhub.service;

import com.hotelhub.exception.NotFoundException;
import com.hotelhub.exception.UndoNotAllowedException;
import com.hotelhub.model.Booking;
import com.hotelhub.model.BookingBuilder;
import com.hotelhub.model.Payment;
import com.hotelhub.notification.BookingEvent;
import com.hotelhub.notification.BookingEventPublisher;
import com.hotelhub.notification.BookingEventType;
import com.hotelhub.payment.PaymentService;
import com.hotelhub.pricing.PricingService;
import com.hotelhub.pricing.RefundPolicy;
import com.hotelhub.repository.BookingRepository;
import com.hotelhub.state.CheckedInState;
import com.hotelhub.state.ConfirmedState;
import com.hotelhub.state.PendingState;
import com.hotelhub.value.Money;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class BookingService {
    private final BookingRepository bookings;
    private final AvailabilityService availability;
    private final PricingService pricing;
    private final PaymentService payments;
    //private final PricingService refundPolicy;
    private final BookingEventPublisher publisher;
    private final Clock clock;
    private final RefundPolicy refundPolicy;

    public BookingService(BookingRepository bookings,
                          AvailabilityService availability,
                          PricingService pricing,
                          PaymentService payments,
                          RefundPolicy refundPolicy,
                          BookingEventPublisher publisher,
                          Clock clock) {
        this.bookings = bookings;
        this.availability = availability;
        this.pricing = pricing;
        this.payments = payments;
        this.refundPolicy = (RefundPolicy) refundPolicy;
        this.publisher = publisher;
        this.clock = clock;
    }

    public Booking createBooking(BookingBuilder builder) {
        int id = bookings.nextId();
        Booking booking = builder.id(id).build();
        availability.ensureAvailable(booking.getRoom(), booking.getDateRange());
        Money total = pricing.calculateTotal(booking);
        booking.setTotalPrice(total);
        bookings.save(booking);
        publish(booking, BookingEventType.BOOKING_CREATED);
        return booking;
    }

    public void pay(int bookingId) {
        Booking booking = findBooking(bookingId);
        Payment payment = payments.charge(booking);
        booking.pay(payment);
        publish(booking, BookingEventType.PAYMENT_CONFIRMED);
    }

    public void checkIn(int bookingId) {
        Booking booking = findBooking(bookingId);
        booking.checkIn(today());
        publish(booking, BookingEventType.CHECKED_IN);
    }

    public void checkOut(int bookingId) {
        Booking booking = findBooking(bookingId);
        booking.checkOut();
        publish(booking, BookingEventType.CHECKED_OUT);
    }

    public Money cancel(int bookingId) {
        Booking booking = findBooking(bookingId);
        Money refund = booking.cancel((RefundPolicy) refundPolicy, today());
        if (booking.getPayment().isPresent() && refund.isGreaterThan(Money.zero())) {
            payments.refund(booking.getPayment().get(), refund);
        }
        publish(booking, BookingEventType.CANCELLED);
        return refund;
    }

    public void markNoShow(int bookingId) {
        Booking booking = findBooking(bookingId);
        booking.markNoShow(today());
        publish(booking, BookingEventType.NO_SHOW);
    }

    public Booking findBooking(int id) {
        return bookings.findById(id)
                .orElseThrow(() -> new NotFoundException("Booking #" + id + " not found."));
    }

    public List<Booking> listBookings() {
        return bookings.findAll();
    }

    public void undoCreate(int bookingId) {
        Booking booking = findBooking(bookingId);
        if (booking.getPayment().isPresent()) {
            throw new UndoNotAllowedException("Cannot undo booking creation after payment has been made.");
        }
        bookings.remove(bookingId);
    }

    public void undoCheckIn(int bookingId) {
        Booking booking = findBooking(bookingId);
        booking.getRoom().markAvailable();
        booking.setState(new ConfirmedState());
    }

    public void undoCheckOut(int bookingId) {
        Booking booking = findBooking(bookingId);
        booking.getRoom().markOccupied();
        booking.setState(new CheckedInState());
    }

    public void undoCancel(int bookingId) {
        Booking booking = findBooking(bookingId);
        if (booking.getRefundAmount().isGreaterThan(Money.zero())) {
            throw new UndoNotAllowedException(
                    "Cannot undo cancellation: a refund of " + booking.getRefundAmount() + " has already been paid.");
        }
        if (booking.getPayment().isPresent()) {
            booking.setState(new ConfirmedState());
        } else {
            booking.setState(new PendingState());
        }
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    private void publish(Booking booking, BookingEventType type) {
        publisher.publish(new BookingEvent(booking, type, LocalDateTime.now(clock)));
    }
}