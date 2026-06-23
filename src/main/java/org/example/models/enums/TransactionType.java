package org.example.models.enums;
import lombok.Data;
import lombok.Getter;

@Getter
public enum TransactionType {

    ACCOUNT_TRANSFER,
    CASH_DEPOSIT,
    CASH_WITHDRAWAL,
    MERCHANT_PAYMENT,
    REFUND,
    REVERSAL
}