package org.example.models;
import lombok.Getter;

@Getter
public enum TransactionType {
    TRANSFER,
    TOP_UP,
    REFUND,
    CASHBACK
}
