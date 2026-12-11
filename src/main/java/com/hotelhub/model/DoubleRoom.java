package com.hotelhub.model;

import com.hotelhub.value.Money;

public class DoubleRoom extends Room {
    public DoubleRoom(int number, RoomStatus status) {
        super(number, status);
    }

    @Override
    public String getTypeName() {
        return "DOUBLE";
    }

    @Override
    public Money calculateRoomCharge(int nights) {
        // 80 per night + 10 breakfast per night = 90 per night
        return Money.of("90").multiply(nights);
    }
}