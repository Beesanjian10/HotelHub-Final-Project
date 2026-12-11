package com.hotelhub.repository;

import com.hotelhub.model.Guest;
import com.hotelhub.value.Email;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryGuestRepository implements GuestRepository {
    private final Map<String, Guest> guests = new LinkedHashMap<>();

    @Override
    public void save(Guest guest) {
        guests.put(guest.getEmail().getValue().toLowerCase(), guest);
    }

    @Override
    public Optional<Guest> findByEmail(Email email) {
        return Optional.ofNullable(guests.get(email.getValue().toLowerCase()));
    }

    @Override
    public List<Guest> findAll() {
        return Collections.unmodifiableList(new ArrayList<>(guests.values()));
    }
}