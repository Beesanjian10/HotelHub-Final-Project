package com.hotelhub.value;

import com.hotelhub.exception.InvalidBookingException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public final class DateRange {
    private final LocalDate checkIn;
    private final LocalDate checkOut;

    public DateRange(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null) {
            throw new InvalidBookingException("Check-in and check-out dates are required.");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new InvalidBookingException("Check-out date must be after check-in date.");
        }
        this.checkIn = checkIn;
        this.checkOut = checkOut;
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    public int nights() {
        return (int) ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    public boolean overlaps(DateRange other) {
        // Same-day turnover is allowed: checkIn < other.checkOut AND other.checkIn < checkOut
        return this.checkIn.isBefore(other.checkOut) && other.checkIn.isBefore(this.checkOut);
    }

    public int overlapNights(LocalDate start, LocalDate end) {
        LocalDate maxStart = checkIn.isAfter(start) ? checkIn : start;
        LocalDate minEnd = checkOut.isBefore(end) ? checkOut : end;
        if (!minEnd.isAfter(maxStart)) {
            return 0;
        }
        return (int) ChronoUnit.DAYS.between(maxStart, minEnd);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DateRange)) return false;
        DateRange dateRange = (DateRange) o;
        return Objects.equals(checkIn, dateRange.checkIn) && Objects.equals(checkOut, dateRange.checkOut);
    }

    @Override
    public int hashCode() {
        return Objects.hash(checkIn, checkOut);
    }
}