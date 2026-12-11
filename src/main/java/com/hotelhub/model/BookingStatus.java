package com.hotelhub.model;

public enum BookingStatus {
    PENDING(false),
    CONFIRMED(true),
    CHECKED_IN(true),
    CHECKED_OUT(true),
    CANCELLED(false),
    NO_SHOW(false);

    private final boolean revenueGenerating;

    BookingStatus(boolean revenueGenerating) {
        this.revenueGenerating = revenueGenerating;
    }

    public boolean countsAsRevenue() {
        return revenueGenerating;
    }
}