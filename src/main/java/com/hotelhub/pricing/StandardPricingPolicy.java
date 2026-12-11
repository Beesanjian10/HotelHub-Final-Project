package com.hotelhub.pricing;

import com.hotelhub.model.Guest;
import com.hotelhub.value.DateRange;
import com.hotelhub.value.Money;

import java.math.BigDecimal;
import java.time.Month;

public class StandardPricingPolicy implements PricingPolicy {
    @Override
    public Money applyAdjustments(Money subtotal, Guest guest, DateRange stay) {
        Money current = applySummer(subtotal, stay);
        current = applyLongStay(current, stay);
        current = applyMembership(current, guest);
        return current;
    }

    private Money applySummer(Money amount, DateRange stay) {
        Month checkInMonth = stay.getCheckIn().getMonth();
        if (checkInMonth == Month.JULY || checkInMonth == Month.AUGUST) {
            return amount.multiply(new BigDecimal("1.20"));
        }
        return amount;
    }

    private Money applyLongStay(Money amount, DateRange stay) {
        if (stay.nights() >= 7) {
            return amount.multiply(new BigDecimal("0.90"));
        }
        return amount;
    }

    private Money applyMembership(Money amount, Guest guest) {
        return amount.multiply(guest.getMembership().getDiscountFactor());
    }
}