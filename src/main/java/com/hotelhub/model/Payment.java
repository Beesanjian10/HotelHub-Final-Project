package com.hotelhub.model;

import com.hotelhub.value.Money;

public class Payment {
    private final String provider;
    private final String transactionId;
    private final Money amount;
    private Money refundedAmount;

    public Payment(String provider, String transactionId, Money amount) {
        this.provider = provider;
        this.transactionId = transactionId;
        this.amount = amount;
        this.refundedAmount = Money.zero();
    }

    public String getProvider() {
        return provider;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public Money getAmount() {
        return amount;
    }

    public Money getRefundedAmount() {
        return refundedAmount;
    }

    public void markRefunded(Money refund) {
        this.refundedAmount = refund;
    }

    public boolean isRefunded() {
        return refundedAmount.isGreaterThan(Money.zero());
    }
}