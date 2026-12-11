package com.hotelhub.pricing;

import com.hotelhub.model.Guest;
import com.hotelhub.value.DateRange;
import com.hotelhub.value.Money;

import java.math.BigDecimal;

public class RamadanOfferPolicy implements PricingPolicy {
    @Override
    public Money applyAdjustments(Money subtotal, Guest guest, DateRange stay) {
        return subtotal.multiply(new BigDecimal("0.85"));
    }
}