package com.hotelhub.payment;

import com.hotelhub.exception.NotFoundException;
import com.hotelhub.model.Booking;
import com.hotelhub.model.Payment;
import com.hotelhub.value.Money;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PaymentService {
    private final Map<String, PaymentGateway> gateways = new HashMap<>();
    private String activeProvider;

    public PaymentService(List<PaymentGateway> gatewayList, String activeProvider) {
        for (PaymentGateway gateway : gatewayList) {
            gateways.put(gateway.getName().toUpperCase(), gateway);
        }
        switchProvider(activeProvider);
    }

    public void switchProvider(String name) {
        String key = name.trim().toUpperCase();
        if (!gateways.containsKey(key)) {
            throw new NotFoundException("Unknown payment provider: " + name);
        }
        this.activeProvider = key;
    }

    public String getActiveProviderName() {
        return activeProvider;
    }

    public Payment charge(Booking booking) {
        PaymentGateway gateway = gateways.get(activeProvider);
        String reference = "BOOKING-" + booking.getId();
        String txId = gateway.charge(booking.getTotalPrice(), reference);
        return new Payment(gateway.getName(), txId, booking.getTotalPrice());
    }

    public void refund(Payment payment, Money amount) {
        if (amount.isZero()) {
            return;
        }
        PaymentGateway originalGateway = gateways.get(payment.getProvider().toUpperCase());
        if (originalGateway == null) {
            throw new NotFoundException("Payment provider not found for refund: " + payment.getProvider());
        }
        originalGateway.refund(payment.getTransactionId(), amount);
        payment.markRefunded(amount);
    }
}