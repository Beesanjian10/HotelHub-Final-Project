package com.hotelhub.repository;

import com.hotelhub.model.HousekeepingTask;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryHousekeepingTaskRepository implements HousekeepingTaskRepository {
    private final Map<Integer, HousekeepingTask> tasks = new LinkedHashMap<>();
    private int sequence = 0;

    @Override
    public void save(HousekeepingTask task) {
        tasks.put(task.getId(), task);
    }

    @Override
    public void removeTask(HousekeepingTask task) {
        tasks.remove(task.getId());
    }

    @Override
    public List<HousekeepingTask> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(tasks.values()));
    }

    @Override
    public Optional<HousekeepingTask> findByBookingId(int bookingId) {
        for (HousekeepingTask task : tasks.values()) {
            if (task.getBookingId() == bookingId) {
                return Optional.of(task);
            }
        }
        return Optional.empty();
    }

    @Override
    public int nextId() {
        sequence++;
        return sequence;
    }
}