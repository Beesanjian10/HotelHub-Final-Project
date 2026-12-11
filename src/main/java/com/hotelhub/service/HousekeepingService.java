package com.hotelhub.service;

import com.hotelhub.exception.NotFoundException;
import com.hotelhub.model.HousekeepingTask;
import com.hotelhub.model.Room;
import com.hotelhub.repository.HousekeepingTaskRepository;
import com.hotelhub.repository.RoomRepository;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class HousekeepingService {
    private final HousekeepingTaskRepository tasks;
    private final RoomRepository rooms;

    public HousekeepingService(HousekeepingTaskRepository tasks, RoomRepository rooms) {
        this.tasks = tasks;
        this.rooms = rooms;
    }

    public HousekeepingTask createTask(Room room, int bookingId) {
        HousekeepingTask task = new HousekeepingTask(tasks.nextId(), room, bookingId);
        tasks.save(task);
        return task;
    }

    public void removeTaskForBooking(int bookingId) {
        Optional<HousekeepingTask> found = tasks.findByBookingId(bookingId);
        if (found.isPresent()) {
            tasks.removeTask(found.get());
        }
    }

    public List<HousekeepingTask> listTasks() {
        return tasks.findAll();
    }

    public List<HousekeepingTask> listOpenTasks() {
        List<HousekeepingTask> open = new ArrayList<>();
        for (HousekeepingTask task : tasks.findAll()) {
            if (!task.isCompleted()) {
                open.add(task);
            }
        }
        return Collections.unmodifiableList(open);
    }

    public void markCleaned(int roomNumber) {
        Room room = rooms.findByNumber(roomNumber)
                .orElseThrow(() -> new NotFoundException("Room #" + roomNumber + " not found."));
        room.markAvailable();

        for (HousekeepingTask task : tasks.findAll()) {
            if (!task.isCompleted() && task.getRoom().getNumber() == roomNumber) {
                task.complete();
            }
        }
    }
}