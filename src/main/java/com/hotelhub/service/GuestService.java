package com.hotelhub.service;

import com.hotelhub.exception.NotFoundException;
import com.hotelhub.model.Guest;
import com.hotelhub.model.MembershipLevel;
import com.hotelhub.repository.GuestRepository;
import com.hotelhub.value.Email;
import java.util.List;

public class GuestService {
    private final GuestRepository guests;

    public GuestService(GuestRepository guests) {
        this.guests = guests;
    }

    public Guest register(String name, String emailText, String phone, MembershipLevel level) {
        Email email = new Email(emailText);
        Guest guest = new Guest(name, email, phone, level);
        guests.save(guest);
        return guest;
    }

    public Guest findByEmail(String emailText) {
        Email email = new Email(emailText);
        return guests.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Guest not found with email: " + emailText));
    }

    public List<Guest> listGuests() {
        return guests.findAll();
    }
}