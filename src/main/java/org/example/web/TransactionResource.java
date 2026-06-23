package org.example.web;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.example.models.dto.TransferRequest;
import org.example.models.dto.TransferResponse;
import org.example.models.error.ErrorResponse;
import org.example.service.TransactionService;

import javax.validation.Valid;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

/**
 * REST resource for transaction operations.
 *
 * <p>All responses use {@code application/json}. Bean Validation
 * ({@link Valid}) is applied to the request body; Dropwizard surfaces
 * constraint violations as 422 Unprocessable Entity automatically.
 */
@Singleton
@Path("/transactions/v1")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TransactionResource {

    private final TransactionService transactionService;

    @Inject
    public TransactionResource(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    /**
     * Initiates an account-to-account fund transfer.
     *
     * <pre>
     * POST /transactions/transfer
     * {
     *   "requestId":             "uuid",
     *   "sourceAccountId":       "acc-001",
     *   "destinationAccountId":  "acc-002",
     *   "amount":                100.00
     * }
     * </pre>
     */
    @POST
    @Path("/transfer")
    @Operation(
            summary     = "Transfer funds between two accounts",
            description = "Idempotent: repeat calls with the same requestId return the original result.",
            responses   = {
                    @ApiResponse(responseCode = "200", description = "Transfer accepted",
                            content = @Content(schema = @Schema(implementation = TransferResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Validation error or business rule violation",
                            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                    @ApiResponse(responseCode = "500", description = "Internal server error",
                            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
            }
    )
    public Response transfer(@Valid TransferRequest request) {
        TransferResponse response = transactionService.transfer(request);
        return Response.ok(response).build();
    }
}

