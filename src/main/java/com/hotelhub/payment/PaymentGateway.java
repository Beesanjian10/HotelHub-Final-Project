package com.hotelhub.payment;

import com.hotelhub.value.Money;

public interface PaymentGateway {
    String getName();
    String charge(Money amount, String reference);
    void refund(String transactionId, Money amount);
}