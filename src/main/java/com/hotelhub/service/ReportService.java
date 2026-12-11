package com.hotelhub.service;

import com.hotelhub.model.Booking;
import com.hotelhub.model.BookingStatus;
import com.hotelhub.repository.BookingRepository;
import com.hotelhub.repository.RoomRepository;
import com.hotelhub.value.Money;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

public class ReportService {
    private final BookingRepository bookings;
    private final RoomRepository rooms;
    private final List<ReportWriter> writers;

    public ReportService(BookingRepository bookings, RoomRepository rooms, List<ReportWriter> writers) {
        this.bookings = bookings;
        this.rooms = rooms;
        this.writers = writers;
    }

    public MonthlyReport generate(YearMonth month) {
        LocalDate monthStart = month.atDay(1);
        LocalDate monthEndExclusive = month.plusMonths(1).atDay(1);

        int bookedRoomNights = 0;
        Money revenue = Money.zero();

        for (Booking b : bookings.findAll()) {
            BookingStatus status = b.getStatus();
            if (status.countsAsRevenue()) {
                int overlap = b.getDateRange().overlapNights(monthStart, monthEndExclusive);
                bookedRoomNights += overlap;
                if (YearMonth.from(b.getDateRange().getCheckIn()).equals(month)) {
                    revenue = revenue.add(b.getTotalPrice());
                }
            } else if (status == BookingStatus.CANCELLED && b.getPayment().isPresent()) {
                if (YearMonth.from(b.getDateRange().getCheckIn()).equals(month)) {
                    Money kept = b.getTotalPrice().subtract(b.getRefundAmount());
                    revenue = revenue.add(kept);
                }
            }
        }

        int totalRooms = rooms.findAll().size();
        int totalCapacity = totalRooms * month.lengthOfMonth();
        BigDecimal occupancyRate = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        if (totalCapacity > 0) {
            occupancyRate = BigDecimal.valueOf(bookedRoomNights)
                    .multiply(new BigDecimal("100"))
                    .divide(BigDecimal.valueOf(totalCapacity), 2, RoundingMode.HALF_UP);
        }

        MonthlyReport report = new MonthlyReport(month, bookedRoomNights, occupancyRate, revenue.rounded());
        for (ReportWriter writer : writers) {
            writer.write(report);
        }
        return report;
    }
}