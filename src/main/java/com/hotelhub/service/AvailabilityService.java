package com.hotelhub.service;

import com.hotelhub.exception.RoomNotAvailableException;
import com.hotelhub.model.Booking;
import com.hotelhub.model.BookingStatus;
import com.hotelhub.model.Room;
import com.hotelhub.repository.BookingRepository;
import com.hotelhub.value.DateRange;
import java.util.List;

public class AvailabilityService {
    private final BookingRepository bookings;

    public AvailabilityService(BookingRepository bookings) {
        this.bookings = bookings;
    }

    public void ensureAvailable(Room room, DateRange stay) {
        if (!room.isBookable()) {
            throw new RoomNotAvailableException(
                    "Room " + room.getNumber() + " cannot be booked because its status is " + room.getStatus());
        }
        List<Booking> existing = bookings.findByRoomNumber(room.getNumber());
        for (Booking b : existing) {
            BookingStatus status = b.getStatus();
            if (status == BookingStatus.CANCELLED || status == BookingStatus.NO_SHOW) {
                continue;
            }
            if (b.getDateRange().overlaps(stay)) {
                throw new RoomNotAvailableException(
                        "Room " + room.getNumber() + " is already booked for overlapping dates.");
            }
        }
    }
}