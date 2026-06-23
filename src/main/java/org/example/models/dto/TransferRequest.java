package org.example.models.dto;

import lombok.*;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransferRequest {

    @NotEmpty
    private String requestId;

    @NotEmpty
    private String sourceAccountId;

    @NotEmpty
    private String destinationAccountId;

    @NotNull
    @DecimalMin(value = "0.01")
    private BigDecimal amount;
}