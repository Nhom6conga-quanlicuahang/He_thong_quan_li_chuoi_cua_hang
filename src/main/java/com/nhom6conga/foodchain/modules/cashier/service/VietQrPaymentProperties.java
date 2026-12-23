package com.nhom6conga.foodchain.modules.cashier.service;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "vietqr")
public class VietQrPaymentProperties {
    public enum Mode {
        DEMO,
        BANK_TRANSFER
    }

    private Mode mode = Mode.DEMO;
    private String bankId;
    private String accountNumber;
    private String accountName;

    public Mode getMode() {
        return mode;
    }

    public void setMode(Mode mode) {
        this.mode = mode;
    }

    public String getBankId() {
        return bankId;
    }

    public void setBankId(String bankId) {
        this.bankId = bankId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getAccountName() {
        return accountName;
    }

    public void setAccountName(String accountName) {
        this.accountName = accountName;
    }

    public boolean isConfigured() {
        return mode == Mode.DEMO || hasBankAccount();
    }

    public boolean isDemoMode() {
        return mode == Mode.DEMO;
    }

    public boolean hasBankAccount() {
        return hasText(bankId) && hasText(accountNumber) && hasText(accountName)
                && bankId.matches("[A-Za-z0-9]+")
                && accountNumber.matches("[A-Za-z0-9]+");
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
