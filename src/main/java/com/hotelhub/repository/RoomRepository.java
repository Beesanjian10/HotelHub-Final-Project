package com.hotelhub.repository;

import com.hotelhub.model.Room;
import java.util.List;
import java.util.Optional;

public interface RoomRepository {
    void save(Room room);
    Optional<Room> findByNumber(int number);
    List<Room> findAll();
}