package com.hotelhub.pricing;

import com.hotelhub.value.Money;

public class LateCheckoutDecorator extends PriceCalculatorDecorator {
    public LateCheckoutDecorator(PriceCalculator wrapped) {
        super(wrapped);
    }

    @Override
    protected Money extraCharge() {
        return Money.of("25");
    }
}