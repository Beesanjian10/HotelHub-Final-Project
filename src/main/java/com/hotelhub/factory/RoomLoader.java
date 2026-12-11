package com.hotelhub.factory;

import com.hotelhub.model.Room;
import com.hotelhub.model.RoomStatus;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class RoomLoader {
    private final RoomFactoryRegistry registry;

    public RoomLoader(RoomFactoryRegistry registry) {
        this.registry = registry;
    }

    public List<Room> load(Path file) {
        List<Room> rooms = new ArrayList<>();
        if (file == null || !Files.exists(file)) {
            return rooms;
        }
        try {
            List<String> lines = Files.readAllLines(file);
            for (String line : lines) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                rooms.add(parseLine(trimmed));
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to load rooms from " + file, e);
        }
        return rooms;
    }

    private Room parseLine(String line) {
        // Supports both "TYPE;NUMBER[;STATUS]" and "TYPE: NUMBER [STATUS]"
        String[] parts = line.contains(";")
                ? line.split(";")
                : line.split(":");

        if (parts.length < 2) {
            throw new IllegalArgumentException("Invalid room line: " + line);
        }

        String type = parts[0].trim();
        String[] tokens = parts[1].trim().split("\\s+");

        int number = Integer.parseInt(tokens[0]);
        RoomStatus status = RoomStatus.AVAILABLE;

        if (parts.length >= 3 && !parts[2].trim().isEmpty()) {
            status = RoomStatus.valueOf(parts[2].trim().toUpperCase());
        } else if (tokens.length > 1) {
            status = RoomStatus.valueOf(tokens[1].toUpperCase());
        }

        RoomFactory factory = registry.get(type);
        return factory.create(number, status);
    }
}