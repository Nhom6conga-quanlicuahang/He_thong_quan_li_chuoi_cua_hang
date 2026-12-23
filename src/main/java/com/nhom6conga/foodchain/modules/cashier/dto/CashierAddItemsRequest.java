package com.nhom6conga.foodchain.modules.cashier.dto;

import java.util.List;

public record CashierAddItemsRequest(Long paymentId, List<CashierCheckoutRequest.Line> items) {}
