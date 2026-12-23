package com.nhom6conga.foodchain.modules.cashier.dto;

public record BankTransferConfirmationRequest(Long paymentId, String bankReference) {}
