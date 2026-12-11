package com.hotelhub.model;

import com.hotelhub.value.Money;

public class SingleRoom extends Room {
    public SingleRoom(int number, RoomStatus status) {
        super(number, status);
    }

    @Override
    public String getTypeName() {
        return "SINGLE";
    }

    @Override
    public Money calculateRoomCharge(int nights) {
        return Money.of("50").multiply(nights);
    }
}