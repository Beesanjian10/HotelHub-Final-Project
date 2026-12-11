package com.hotelhub.pricing;

import com.hotelhub.model.Guest;
import com.hotelhub.value.DateRange;
import com.hotelhub.value.Money;

public interface PricingPolicy {
    Money applyAdjustments(Money subtotal, Guest guest, DateRange stay);
}