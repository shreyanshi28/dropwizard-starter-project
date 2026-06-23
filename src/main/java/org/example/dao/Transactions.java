package org.example.dao;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.models.Source;
import org.example.models.TransactionState;
import org.example.models.TransactionType;

import java.math.BigDecimal;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transactions {

    private String transactionId;
    private String requestId;
    private BigDecimal amount;
    private TransactionState state;
    private Date createdAt;
    private Date updatedAt;
    private String parentTransactionId;
    private String receiverWalletId;
    private String senderWalletId;
    private TransactionType transactionType;
    private Source source;
}
