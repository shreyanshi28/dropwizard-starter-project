package org.example.models.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.example.entity.Account;
import org.example.entity.Transaction;

import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
@Builder
public class TransactionContext {

    private TransferRequest request;

    private Transaction transaction;

    private Account sourceAccount;

    private Account destinationAccount;

    @Builder.Default
    private Map<String, Object> metadata = new HashMap<>();
}