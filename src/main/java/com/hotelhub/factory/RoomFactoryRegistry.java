package com.hotelhub.factory;

import com.hotelhub.exception.UnknownRoomTypeException;
import java.util.HashMap;
import java.util.Map;

public class RoomFactoryRegistry {
    private final Map<String, RoomFactory> factories = new HashMap<>();

    public void register(String typeName, RoomFactory factory) {
        factories.put(typeName.trim().toUpperCase(), factory);
    }

    public RoomFactory get(String typeName) {
        String key = typeName.trim().toUpperCase();
        RoomFactory factory = factories.get(key);
        if (factory == null) {
            throw new UnknownRoomTypeException("Unknown room type: " + typeName);
        }
        return factory;
    }
}