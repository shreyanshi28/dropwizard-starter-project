package org.example.dao;

import lombok.*;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Ledger {
    private String ledgerId;
    private String transactionId;
    private String walletId;
    private String entryType;
    private BigDecimal amount;
    private Date createdAt;
}
