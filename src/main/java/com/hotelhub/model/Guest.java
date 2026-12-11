package com.hotelhub.model;

import com.hotelhub.value.Email;
import java.util.Optional;

public class Guest {
    private final String name;
    private final Email email;
    private final String phone;
    private final MembershipLevel membership;

    public Guest(String name, Email email, String phone, MembershipLevel membership) {
        this.name = name;
        this.email = email;
        if (phone != null && !phone.trim().isEmpty()) {
            this.phone = phone.trim();
        } else {
            this.phone = null;
        }
        this.membership = membership != null ? membership : MembershipLevel.REGULAR;
    }

    public String getName() {
        return name;
    }

    public Email getEmail() {
        return email;
    }

    public Optional<String> getPhone() {
        return Optional.ofNullable(phone);
    }

    public boolean hasPhone() {
        return phone != null;
    }

    public MembershipLevel getMembership() {
        return membership;
    }
}