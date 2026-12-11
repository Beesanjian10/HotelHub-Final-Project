package com.hotelhub.factory;

import com.hotelhub.model.Room;
import com.hotelhub.model.RoomStatus;

public interface RoomFactory {
    Room create(int number, RoomStatus status);
}