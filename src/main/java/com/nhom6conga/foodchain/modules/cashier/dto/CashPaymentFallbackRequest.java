package com.nhom6conga.foodchain.modules.cashier.dto;

import java.math.BigDecimal;

public record CashPaymentFallbackRequest(Long paymentId, BigDecimal amountReceived) {}
