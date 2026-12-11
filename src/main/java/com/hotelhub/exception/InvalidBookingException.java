package com.hotelhub.exception;

public class InvalidBookingException extends HotelException {
    public InvalidBookingException(String message) {
        super(message);
    }
}