package org.example.web;

import com.google.inject.Inject;
import io.swagger.v3.oas.annotations.Operation;
import org.example.wallet.Wallet;
import org.example.wallet.WalletService;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Path("/wallets")
@Produces(MediaType.APPLICATION_JSON)
public class WalletResource {

    private final WalletService walletService;

    @Inject
    public WalletResource(WalletService walletService) {
        this.walletService = walletService;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(summary = "Create Wallet")
    public Response createWallet(Map<String, Object> body) {
        Object rawUserId = body == null ? null : body.get("userId");

        if (!(rawUserId instanceof String) || ((String) rawUserId).isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", "userId is required"))
                    .build();
        }

        Wallet wallet = walletService.create((String) rawUserId);

        return Response.status(Response.Status.CREATED)
                .entity(toPayload(wallet))
                .build();
    }

    @GET
    @Operation(summary = "List Wallets")
    public Response listWallets() {
        List<Map<String, Object>> wallets = walletService.findAll()
                .stream()
                .map(this::toPayload)
                .toList();

        return Response.ok(wallets)
                .build();
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Get Wallet By Id")
    public Response getWallet(@PathParam("id") Long id) {
        Optional<Wallet> wallet = walletService.findById(id);

        if (wallet.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("error", "wallet not found"))
                    .build();
        }

        return Response.ok(toPayload(wallet.get()))
                .build();
    }

    @GET
    @Path("/by-user/{userId}")
    @Operation(summary = "Get Wallet By User Id")
    public Response getWalletByUserId(@PathParam("userId") String userId) {
        Optional<Wallet> wallet = walletService.findByUserId(userId);

        if (wallet.isEmpty()) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("error", "wallet not found"))
                    .build();
        }

        return Response.ok(toPayload(wallet.get()))
                .build();
    }

    private Map<String, Object> toPayload(Wallet wallet) {
        return Map.of(
                "id", wallet.getId(),
                "userId", wallet.getUserId(),
                "balance", wallet.getBalance(),
                "createdAt", wallet.getCreatedAt(),
                "updatedAt", wallet.getUpdatedAt(),
                "version", wallet.getVersion());
    }
}

