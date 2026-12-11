package com.hotelhub.pricing;

public enum ExtraType {
    EXTRA_BED {
        @Override
        public PriceCalculator decorate(PriceCalculator base, int nights) {
            return new ExtraBedDecorator(base, nights);
        }
    },
    AIRPORT_PICKUP {
        @Override
        public PriceCalculator decorate(PriceCalculator base, int nights) {
            return new AirportPickupDecorator(base);
        }
    },
    LATE_CHECKOUT {
        @Override
        public PriceCalculator decorate(PriceCalculator base, int nights) {
            return new LateCheckoutDecorator(base);
        }
    };

    public abstract PriceCalculator decorate(PriceCalculator base, int nights);
}