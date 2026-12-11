package com.hotelhub.util;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

public class AdjustableClock extends Clock {
    private LocalDate today;
    private final ZoneId zone;

    public AdjustableClock(LocalDate start) {
        this(start, ZoneId.systemDefault());
    }

    public AdjustableClock(LocalDate start, ZoneId zone) {
        this.today = start;
        this.zone = zone;
    }

    public void setDate(LocalDate date) {
        this.today = date;
    }

    public LocalDate getDate() {
        return today;
    }

    @Override
    public ZoneId getZone() {
        return zone;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return new AdjustableClock(today, zone);
    }

    @Override
    public Instant instant() {
        return today.atTime(12, 0).atZone(zone).toInstant();
    }
}