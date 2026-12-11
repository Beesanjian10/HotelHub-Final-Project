package com.hotelhub.model;

import java.math.BigDecimal;

public enum MembershipLevel {
    REGULAR(new BigDecimal("1.00"), false),
    SILVER(new BigDecimal("0.95"), false),
    GOLD(new BigDecimal("0.90"), true);

    private final BigDecimal discountFactor;
    private final boolean fullRefundGuarantee;

    MembershipLevel(BigDecimal discountFactor, boolean fullRefundGuarantee) {
        this.discountFactor = discountFactor;
        this.fullRefundGuarantee = fullRefundGuarantee;
    }

    public BigDecimal getDiscountFactor() {
        return discountFactor;
    }

    public boolean hasFullRefundGuarantee() {
        return fullRefundGuarantee;
    }
}