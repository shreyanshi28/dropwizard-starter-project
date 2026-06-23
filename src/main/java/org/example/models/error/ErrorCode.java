package org.example.models.error;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@AllArgsConstructor
public enum ErrorCode {

    ACCOUNT_NOT_FOUND(
            "ACC_001",
            "Account not found",
            404
    ),

    ACCOUNT_INACTIVE(
            "ACC_002",
            "Account is not active",500
    ),

    INSUFFICIENT_BALANCE(
            "ACC_003",
            "Insufficient balance",500
    ),

    INVALID_AMOUNT(
            "TXN_001",
            "Transaction amount must be greater than zero",501
    ),

    TRANSACTION_LIMIT_EXCEEDED(
            "TXN_002",
            "Transaction limit exceeded",502
    ),

    DUPLICATE_REQUEST(
            "TXN_003",
            "Duplicate request detected",502
    ),

    INVALID_STATUS_TRANSITION(
            "TXN_004",
            "Invalid transaction status transition",503
    ),

    SAME_ACCOUNT_TRANSFER(
            "TXN_005",
            "Source and destination accounts cannot be same",500
    ),

    TRANSACTION_FAILED(
            "TXN_999",
            "Transaction processing failed",
            400
    ),

    INTERNAL_ERROR(
            "SYS_001",
            "An internal server error occurred",
            500
    );

    private final String code;
    private final String message;
    private final int httpStatus;
}
