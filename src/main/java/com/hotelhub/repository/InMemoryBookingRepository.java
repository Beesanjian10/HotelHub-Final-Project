package com.hotelhub.repository;

import com.hotelhub.model.Booking;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryBookingRepository implements BookingRepository {
    private final Map<Integer, Booking> bookings = new LinkedHashMap<>();
    private int sequence = 0;

    @Override
    public void save(Booking booking) {
        bookings.put(booking.getId(), booking);
    }

    @Override
    public Optional<Booking> findById(int id) {
        return Optional.ofNullable(bookings.get(id));
    }

    @Override
    public List<Booking> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(bookings.values()));
    }

    @Override
    public List<Booking> findByRoomNumber(int roomNumber) {
        List<Booking> result = new ArrayList<>();
        for (Booking b : bookings.values()) {
            if (b.getRoom().getNumber() == roomNumber) {
                result.add(b);
            }
        }
        return Collections.unmodifiableList(result);
    }

    @Override
    public void remove(int id) {
        bookings.remove(id);
    }

    @Override
    public int nextId() {
        sequence++;
        return sequence;
    }
}