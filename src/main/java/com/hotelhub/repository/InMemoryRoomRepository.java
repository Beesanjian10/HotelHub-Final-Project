package com.hotelhub.repository;

import com.hotelhub.model.Room;

import java.util.*;


public class InMemoryRoomRepository implements RoomRepository {
    private final Map<Integer, Room> rooms = new LinkedHashMap<>();

    @Override
    public void save(Room room) {
        rooms.put(room.getNumber(), room);
    }

    @Override
    public Optional<Room> findByNumber(int number) {
        return Optional.ofNullable(rooms.get(number));
    }

    @Override
    public List<Room> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(rooms.values()));
    }
}