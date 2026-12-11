package com.hotelhub.model;

import com.hotelhub.pricing.ExtraType;
import com.hotelhub.pricing.PricingService;
import com.hotelhub.pricing.RefundPolicy;
import com.hotelhub.state.BookingState;
import com.hotelhub.state.PendingState;
import com.hotelhub.value.DateRange;
import com.hotelhub.value.Money;

import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;

public class Booking {
    private final int id;
    private final Guest guest;
    private final Room room;
    private final DateRange dateRange;
    private final Set<ExtraType> extras;
    private final String specialRequests;
    private Money totalPrice;
    private BookingState state;
    private Payment payment;
    private Money refundAmount;

    Booking(BookingBuilder builder) {
        this.id = builder.id;
        this.guest = builder.guest;
        this.room = builder.room;
        this.dateRange = new DateRange(builder.checkIn, builder.checkOut);
        this.extras = Collections.unmodifiableSet(new LinkedHashSet<>(builder.extras));
        this.specialRequests = builder.specialRequests;
        this.totalPrice = Money.zero();
        this.state = new PendingState();
        this.refundAmount = Money.zero();
    }

    public int getId() {
        return id;
    }

    public Guest getGuest() {
        return guest;
    }

    public Room getRoom() {
        return room;
    }

    public DateRange getDateRange() {
        return dateRange;
    }

    public int getNights() {
        return dateRange.nights();
    }

    public Set<ExtraType> getExtras() {
        return extras;
    }

    public String getSpecialRequests() {
        return specialRequests;
    }

    public Money getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(Money price) {
        this.totalPrice = price;
    }

    public Optional<Payment> getPayment() {
        return Optional.ofNullable(payment);
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    public Money getRefundAmount() {
        return refundAmount;
    }

    public void setRefundAmount(Money refundAmount) {
        this.refundAmount = refundAmount;
    }

    public BookingStatus getStatus() {
        return state.getStatus();
    }

    public BookingState getState() {
        return state;
    }

    public void setState(BookingState state) {
        this.state = state;
    }

    public void pay(Payment payment) {
        state.pay(this);
        this.payment = payment;
    }

    public void checkIn(LocalDate today) {
        state.checkIn(this, today);
    }

    public void checkOut() {
        state.checkOut(this);
    }

    public Money cancel(RefundPolicy policy, LocalDate today) {
        Money refund = state.cancel(this, (RefundPolicy) policy, today);
        this.refundAmount = refund;
        return refund;
    }

    public void markNoShow(LocalDate today) {
        state.markNoShow(this, today);
    }
}