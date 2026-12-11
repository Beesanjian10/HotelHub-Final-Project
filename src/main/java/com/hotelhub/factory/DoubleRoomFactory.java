package com.hotelhub.factory;

import com.hotelhub.model.DoubleRoom;
import com.hotelhub.model.Room;
import com.hotelhub.model.RoomStatus;

public class DoubleRoomFactory implements RoomFactory {
    @Override
    public Room create(int number, RoomStatus status) {
        return new DoubleRoom(number, status);
    }
}