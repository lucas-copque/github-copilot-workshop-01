package com.company.workshop.payment.model;

import java.math.BigDecimal;
import java.util.Map;

public record PaymentReport(
        long totalPayments,
        long approvedPayments,
        long declinedPayments,
        BigDecimal approvedAmount,
        Map<String, BigDecimal> approvedAmountByCustomer) {

    public PaymentReport {
        approvedAmountByCustomer = Map.copyOf(approvedAmountByCustomer);
    }
}
