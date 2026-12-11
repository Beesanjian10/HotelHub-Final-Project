package com.hotelhub.model;

public class HousekeepingTask {
    private final int id;
    private final Room room;
    private final int bookingId;
    private boolean completed;

    public HousekeepingTask(int id, Room room, int bookingId) {
        this.id = id;
        this.room = room;
        this.bookingId = bookingId;
        this.completed = false;
    }

    public int getId() {
        return id;
    }

    public Room getRoom() {
        return room;
    }

    public int getBookingId() {
        return bookingId;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void complete() {
        this.completed = true;
    }
}