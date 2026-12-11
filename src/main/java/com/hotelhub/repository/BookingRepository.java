package com.hotelhub.repository;

import com.hotelhub.model.Booking;
import java.util.List;
import java.util.Optional;

public interface BookingRepository {
    void save(Booking booking);
    Optional<Booking> findById(int id);
    List<Booking> findAll();
    List<Booking> findByRoomNumber(int roomNumber);
    void remove(int id);
    int nextId();
}