package com.hotelhub.model;

import com.hotelhub.exception.RoomNotReadyException;
import com.hotelhub.value.Money;

public abstract class Room {
    private final int number;
    private RoomStatus status;

    protected Room(int number, RoomStatus status) {
        this.number = number;
        this.status = status;
    }

    public int getNumber() {
        return number;
    }

    public RoomStatus getStatus() {
        return status;
    }

    public abstract String getTypeName();

    public abstract Money calculateRoomCharge(int nights);

    public boolean isBookable() {
        return status.isBookable();
    }

    public void ensureReadyForCheckIn() {
        if (!status.isReadyForCheckIn()) {
            throw new RoomNotReadyException("Room " + number + " is not ready for check-in (status: " + status + ")");
        }
    }

    public void markOccupied() {
        this.status = RoomStatus.OCCUPIED;
    }

    public void markDirty() {
        this.status = RoomStatus.DIRTY;
    }

    public void markAvailable() {
        this.status = RoomStatus.AVAILABLE;
    }

    public void restoreStatus(RoomStatus previousStatus) {
        this.status = previousStatus;
    }

    @Override
    public String toString() {
        return getTypeName() + " #" + number + " [" + status + "]";
    }
}