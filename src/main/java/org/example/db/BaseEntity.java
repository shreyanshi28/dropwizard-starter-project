package org.example.db;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

@Getter
@Setter
@MappedSuperclass
public abstract class BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    @PrePersist
    protected void prePersist() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
        ZonedDateTime zonedDateTime =
                ZonedDateTime.now(ZoneOffset.UTC);

        this.partitionId =
                String.format(
                        "%04d%02d",
                        zonedDateTime.getYear(),
                        zonedDateTime.getMonthValue()
                );
    }

    @Column(
            name = "partition_id",
            nullable = false,
            length = 6
    )
    private String partitionId;

    @PreUpdate
    protected void preUpdate() {
        updatedAt = Instant.now();
    }
}

