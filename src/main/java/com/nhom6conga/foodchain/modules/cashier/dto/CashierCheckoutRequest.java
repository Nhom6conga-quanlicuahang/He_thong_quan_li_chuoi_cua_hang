package com.nhom6conga.foodchain.modules.cashier.dto;

import java.math.BigDecimal;
import java.util.List;

public record CashierCheckoutRequest(
        Long customerId,
        Long voucherKhId,
        String paymentMethod,
        BigDecimal amountReceived,
        String bankReference,
        List<Line> items
) {
    public record Line(Long productId, BigDecimal quantity) {}
}
