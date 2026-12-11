package com.hotelhub.factory;

import com.hotelhub.model.Room;
import com.hotelhub.model.RoomStatus;
import com.hotelhub.model.SuiteRoom;

public class SuiteRoomFactory implements RoomFactory {
    @Override
    public Room create(int number, RoomStatus status) {
        return new SuiteRoom(number, status);
    }
}