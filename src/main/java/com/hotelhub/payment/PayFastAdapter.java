package com.hotelhub.payment;

import com.hotelhub.exception.PaymentDeclinedException;
import com.hotelhub.value.Money;
import com.thirdparty.PayFastClient;

public class PayFastAdapter implements PaymentGateway {
    private final PayFastClient client;
    private final String merchantKey;
    private int txCounter = 1000;

    public PayFastAdapter(PayFastClient client, String merchantKey) {
        this.client = client;
        this.merchantKey = merchantKey;
    }

    @Override
    public String getName() {
        return "PAYFAST";
    }

    @Override
    public String charge(Money amount, String reference) {
        long cents = amount.toCents();
        int code = client.makeTxn(merchantKey, cents, "USD");
        if (code != 0) {
            throw new PaymentDeclinedException("PayFast declined payment (code " + code + ") for amount " + amount);
        }
        txCounter++;
        return "PF-" + txCounter;
    }

    @Override
    public void refund(String transactionId, Money amount) {
        long cents = amount.toCents();
        int code = client.reverseTxn(merchantKey, cents);
        if (code != 0) {
            throw new PaymentDeclinedException("PayFast refund failed (code " + code + ") for amount " + amount);
        }
    }
}