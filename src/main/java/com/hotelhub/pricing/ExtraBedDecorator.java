package com.hotelhub.pricing;

import com.hotelhub.value.Money;

public class ExtraBedDecorator extends PriceCalculatorDecorator {
    private final int nights;

    public ExtraBedDecorator(PriceCalculator wrapped, int nights) {
        super(wrapped);
        this.nights = nights;
    }

    @Override
    protected Money extraCharge() {
        return Money.of("15").multiply(nights);
    }
}