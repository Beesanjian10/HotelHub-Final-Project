package com.hotelhub.payment;

import com.hotelhub.exception.PaymentDeclinedException;
import com.hotelhub.value.Money;
import com.thirdparty.GlobalPayGateway;

public class GlobalPayAdapter implements PaymentGateway {
    private final GlobalPayGateway gateway;
    private final String apiToken;

    public GlobalPayAdapter(GlobalPayGateway gateway, String apiToken) {
        this.gateway = gateway;
        this.apiToken = apiToken;
    }

    @Override
    public String getName() {
        return "GLOBALPAY";
    }

    @Override
    public String charge(Money amount, String reference) {
        try {
            return gateway.charge(apiToken, amount.getAmount(), "USD", reference);
        } catch (Exception e) {
            throw new PaymentDeclinedException("GlobalPay declined payment: " + e.getMessage());
        }
    }

    @Override
    public void refund(String transactionId, Money amount) {
        try {
            gateway.refund(apiToken, transactionId, amount.getAmount());
        } catch (Exception e) {
            throw new PaymentDeclinedException("GlobalPay refund failed: " + e.getMessage());
        }
    }
}