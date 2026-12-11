package com.hotelhub.service;

import com.hotelhub.value.Money;
import java.math.BigDecimal;
import java.time.YearMonth;

public final class MonthlyReport {
    private final YearMonth month;
    private final int bookedRoomNights;
    private final BigDecimal occupancyRate;
    private final Money revenue;

    public MonthlyReport(YearMonth month, int bookedRoomNights, BigDecimal occupancyRate, Money revenue) {
        this.month = month;
        this.bookedRoomNights = bookedRoomNights;
        this.occupancyRate = occupancyRate;
        this.revenue = revenue;
    }

    public YearMonth getMonth() {
        return month;
    }

    public int getBookedRoomNights() {
        return bookedRoomNights;
    }

    public BigDecimal getOccupancyRate() {
        return occupancyRate;
    }

    public Money getRevenue() {
        return revenue;
    }
}