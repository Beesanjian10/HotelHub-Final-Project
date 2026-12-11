package com.hotelhub.service;

import com.hotelhub.model.Booking;
import com.hotelhub.model.BookingStatus;
import com.hotelhub.repository.BookingRepository;
import com.hotelhub.repository.RoomRepository;
import com.hotelhub.value.Money;

import java.math.BigDecimal;

import com.hotelhub.exception.NotFoundException;
import com.hotelhub.model.Room;
import com.hotelhub.repository.RoomRepository;
import java.util.List;

public class RoomService {
    private final RoomRepository rooms;

    public RoomService(RoomRepository rooms) {
        this.rooms = rooms;
    }

    public Room getRoom(int number) {
        return rooms.findByNumber(number)
                .orElseThrow(() -> new NotFoundException("Room #" + number + " not found."));
    }

    public List<Room> listRooms() {
        return rooms.findAll();
    }
}