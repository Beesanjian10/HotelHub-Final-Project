package com.hotelhub.repository;

import com.hotelhub.model.HousekeepingTask;
import java.util.List;
import java.util.Optional;

public interface HousekeepingTaskRepository {
    void save(HousekeepingTask task);
    void removeTask(HousekeepingTask task);
    List<HousekeepingTask> findAll();
    Optional<HousekeepingTask> findByBookingId(int bookingId);
    int nextId();
}