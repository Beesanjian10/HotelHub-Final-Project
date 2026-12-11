package com.hotelhub.pricing;

import com.hotelhub.value.Money;

public abstract class PriceCalculatorDecorator implements PriceCalculator {
    protected final PriceCalculator wrapped;

    protected PriceCalculatorDecorator(PriceCalculator wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public Money calculate() {
        return wrapped.calculate().add(extraCharge());
    }

    protected abstract Money extraCharge();
}