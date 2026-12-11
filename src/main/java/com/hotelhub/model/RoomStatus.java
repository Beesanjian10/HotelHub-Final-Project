package com.hotelhub.model;

public enum RoomStatus {
    AVAILABLE,
    OCCUPIED,
    DIRTY,
    MAINTENANCE;

    public boolean isBookable() {
        return this != MAINTENANCE;
    }

    public boolean isReadyForCheckIn() {
        return this == AVAILABLE;
    }
}