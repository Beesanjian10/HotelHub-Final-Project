package com.hotelhub.pricing;

import com.hotelhub.value.Money;

public class AirportPickupDecorator extends PriceCalculatorDecorator {
    public AirportPickupDecorator(PriceCalculator wrapped) {
        super(wrapped);
    }

    @Override
    protected Money extraCharge() {
        return Money.of("20");
    }
}