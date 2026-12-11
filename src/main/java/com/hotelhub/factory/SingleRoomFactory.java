package com.hotelhub.factory;

import com.hotelhub.model.Room;
import com.hotelhub.model.RoomStatus;
import com.hotelhub.model.SingleRoom;

public class SingleRoomFactory implements RoomFactory {
    @Override
    public Room create(int number, RoomStatus status) {
        return new SingleRoom(number, status);
    }
}