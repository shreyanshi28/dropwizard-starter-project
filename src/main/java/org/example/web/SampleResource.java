package org.example.web;

import com.google.inject.Inject;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.example.messaging.Queues;
import org.example.messaging.RabbitMqService;
import org.example.messaging.actor.OrderCreatedMessage;
import org.example.storage.AerospikeCommands;
import org.example.storage.AerospikeSet;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.Map;

@Path("/demo")
@Produces(MediaType.APPLICATION_JSON)
@Slf4j
public class SampleResource {

    private final RabbitMqService rabbitMqService;
    private final AerospikeCommands aerospikeCommands;

    @Inject
    public SampleResource(
            RabbitMqService rabbitMqService,
            AerospikeCommands aerospikeCommands) {

        this.rabbitMqService = rabbitMqService;
        this.aerospikeCommands = aerospikeCommands;
    }

    @GET
    @Path("/ping")
    @Operation(summary = "Health Check")
    public Response ping() {

        return Response.ok(
                        Map.of(
                                "status",
                                "UP"))
                .build();
    }

    // ============================================================
    // RabbitMQ
    // ============================================================

    @POST
    @Path("/rmq/publish")
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(summary = "Publish RMQ Message")
    public Response publishMessage(
            Map<String, Long> body) {

        rabbitMqService.publish(
                Queues.ORDER_CREATED,
                new OrderCreatedMessage(body.get("name"),body.get("email")));

        return Response.ok(
                        Map.of(
                                "published",
                                true))
                .build();
    }

    // ============================================================
    // Aerospike
    // ============================================================

    @POST
    @Path("/cache/users/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(summary = "Save User Cache")
    public Response saveCache(
            @PathParam("id")
            String id,
            Map<String, Object> body) {

        aerospikeCommands.put(
                AerospikeSet.USER_CACHE,
                id,
                body);

        return Response.ok(
                        Map.of(
                                "saved",
                                true))
                .build();
    }

    @GET
    @Path("/cache/users/{id}")
    @Operation(summary = "Get User Cache")
    public Response getCache(
            @PathParam("id")
            String id) {

        Map<?, ?> result =
                aerospikeCommands.get(
                        AerospikeSet.USER_CACHE,
                        id,
                        Map.class);

        if (result == null) {

            return Response.status(
                            Response.Status.NOT_FOUND)
                    .build();
        }

        return Response.ok(
                        result)
                .build();
    }

    @DELETE
    @Path("/cache/users/{id}")
    @Operation(summary = "Delete User Cache")
    public Response deleteCache(
            @PathParam("id")
            String id) {

        aerospikeCommands.delete(
                AerospikeSet.USER_CACHE,
                id);

        return Response.ok(
                        Map.of(
                                "deleted",
                                true))
                .build();
    }

    // ============================================================
    // Integration Test Endpoint
    // ============================================================

    @POST
    @Path("/all")
    @Operation(summary = "Test MariaDB + RMQ + Aerospike")
    public Response testEverything() {

        rabbitMqService.publish(
                "sample-queue",
                Map.of(
                        "message",
                        "hello"));

        aerospikeCommands.put(
                AerospikeSet.USER_CACHE,
                "test-user",
                Map.of(
                        "name",
                        "john"));

        return Response.ok(
                        Map.of(
                                "database",
                                "OK",
                                "rabbitmq",
                                "OK",
                                "aerospike",
                                "OK"))
                .build();
    }
}