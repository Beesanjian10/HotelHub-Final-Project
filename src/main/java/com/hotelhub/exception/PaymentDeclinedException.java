package com.hotelhub.exception;

public class PaymentDeclinedException extends HotelException {
    public PaymentDeclinedException(String message) {
        super(message);
    }
}