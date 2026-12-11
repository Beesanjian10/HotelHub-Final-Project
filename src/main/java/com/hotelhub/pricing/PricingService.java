package com.hotelhub.pricing;

import com.hotelhub.model.Booking;
import com.hotelhub.value.Money;

import java.math.BigDecimal;
import java.time.LocalDate;

public class PricingService {
    private PricingPolicy activePolicy;

    public PricingService(PricingPolicy initialPolicy) {
        this.activePolicy = initialPolicy;
    }

    public void setActivePolicy(PricingPolicy policy) {
        this.activePolicy = policy;
    }

    public PricingPolicy getActivePolicy() {
        return activePolicy;
    }

    public Money calculateTotal(Booking booking) {
        PriceCalculator calculator = new RoomPriceCalculator(booking.getRoom(), booking.getNights());
        for (ExtraType extra : booking.getExtras()) {
            calculator = extra.decorate(calculator, booking.getNights());
        }
        Money subtotal = calculator.calculate();
        Money adjusted = activePolicy.applyAdjustments(subtotal, booking.getGuest(), booking.getDateRange());
        Money withVat = applyVat(adjusted);
        return withVat.rounded();
    }

    private Money applyVat(Money amount) {
        return amount.multiply(new BigDecimal("1.16"));
    }

}