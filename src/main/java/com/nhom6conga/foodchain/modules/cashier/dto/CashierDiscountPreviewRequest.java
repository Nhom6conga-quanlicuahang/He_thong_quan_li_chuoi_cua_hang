package com.nhom6conga.foodchain.modules.cashier.dto;

import java.util.List;

public record CashierDiscountPreviewRequest(
        Long customerId,
        Long voucherKhId,
        List<CashierCheckoutRequest.Line> items
) {}
