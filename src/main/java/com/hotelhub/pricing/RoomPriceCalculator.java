package com.hotelhub.pricing;

import com.hotelhub.model.Room;
import com.hotelhub.value.Money;

public class RoomPriceCalculator implements PriceCalculator {
    private final Room room;
    private final int nights;

    public RoomPriceCalculator(Room room, int nights) {
        this.room = room;
        this.nights = nights;
    }

    @Override
    public Money calculate() {
        return room.calculateRoomCharge(nights);
    }
}