package org.example.entity;

import lombok.*;
import org.example.models.enums.TransactionState;
import org.example.models.enums.TransactionType;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(
        name = "transactions",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_txn_request_id",
                        columnNames = "request_id"
                )
        },
        indexes = {
                @Index(name = "idx_txn_status",      columnList = "status"),
                @Index(name = "idx_txn_type",        columnList = "transaction_type"),
                @Index(name = "idx_txn_src_acct",    columnList = "source_account_id"),
                @Index(name = "idx_txn_dst_acct",    columnList = "destination_account_id"),
                @Index(name = "idx_txn_partition",   columnList = "partition_id")
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {

    @Id
    @Column(name = "id", length = 64, nullable = false, updatable = false)
    private String id;

    @Column(name = "request_id", length = 64)
    private String requestId;

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false, length = 32)
    private TransactionType transactionType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private TransactionState status;

    @Column(name = "amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @Column(name = "source_account_id", length = 64)
    private String sourceAccountId;

    @Column(name = "destination_account_id", length = 64)
    private String destinationAccountId;

    @Column(name = "failure_reason")
    private String failureReason;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "partition_id", nullable = false, length = 6)
    private String partitionId;

    @PrePersist
    protected void prePersist() {
        Instant now = Instant.now();
        if (createdAt == null) createdAt = now;
        updatedAt = now;
        if (partitionId == null) {
            java.time.ZonedDateTime zdt = java.time.ZonedDateTime.now(java.time.ZoneOffset.UTC);
            partitionId = String.format("%04d%02d", zdt.getYear(), zdt.getMonthValue());
        }
    }

    @PreUpdate
    protected void preUpdate() {
        updatedAt = Instant.now();
    }
}

