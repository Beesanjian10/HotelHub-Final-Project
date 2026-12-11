package com.hotelhub.model;

import com.hotelhub.value.Money;

public class SuiteRoom extends Room {
    public SuiteRoom(int number, RoomStatus status) {
        super(number, status);
    }

    @Override
    public String getTypeName() {
        return "SUITE";
    }

    @Override
    public Money calculateRoomCharge(int nights) {
        // 150 per night + 30 butler per night = 180 per night, plus 25 welcome basket once
        return Money.of("180").multiply(nights).add(Money.of("25"));
    }
}