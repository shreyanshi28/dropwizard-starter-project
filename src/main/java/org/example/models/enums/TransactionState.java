package org.example.models.enums;

import lombok.Getter;

@Getter
public enum TransactionState {

    PENDING,
    IN_PROCESS,
    COMPLETED,
    FAILED,
    REFUND_IN_PROGRESS,
    REFUND_COMPLETED
}
