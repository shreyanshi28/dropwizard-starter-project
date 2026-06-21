package org.example.web;

import com.google.inject.Inject;
import io.swagger.v3.oas.annotations.Operation;
import lombok.extern.slf4j.Slf4j;
import org.example.db.MariaDbCommands;
import org.example.db.SqlResult;
import org.example.messaging.Queues;
import org.example.messaging.RabbitMqService;
import org.example.messaging.actor.OrderCreatedMessage;
import org.example.storage.AerospikeCommands;
import org.example.storage.AerospikeSet;
import org.example.user.User;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.Map;

@Path("/demo")
@Produces(MediaType.APPLICATION_JSON)
@Slf4j
public class SampleResource {

    private final MariaDbCommands mariaDbCommands;
    private final RabbitMqService rabbitMqService;
    private final AerospikeCommands aerospikeCommands;

    @Inject
    public SampleResource(
            MariaDbCommands mariaDbCommands,
            RabbitMqService rabbitMqService,
            AerospikeCommands aerospikeCommands) {

        this.mariaDbCommands = mariaDbCommands;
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
    // MariaDB
    // ============================================================

    @POST
    @Path("/db/users")
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(summary = "Create User")
    public Response createUser(
            Map<String, Object> body) {

        String name =
                (String) body.get("name");

        String email =
                (String) body.get("email");

        SqlResult<User> result =
                mariaDbCommands.execute(
                        """
                        INSERT INTO users(
                            name,
                            email
                        )
                        VALUES(
                            ?,
                            ?
                        )
                        """,
                        User.MAPPER,
                        name,
                        email);

        return Response.ok(
                        Map.of(
                                "generatedId",
                                result.getGeneratedId()))
                .build();
    }

    @GET
    @Path("/db/users/{id}")
    @Operation(summary = "Get User")
    public Response getUser(
            @PathParam("id")
            Long id) {

        SqlResult<Map<String, Object>> result =
                mariaDbCommands.execute(
                        """
                        SELECT *
                        FROM users
                        WHERE id = ?
                        """,
                        rs -> Map.of(
                                "id", rs.getLong("id"),
                                "name", rs.getString("name"),
                                "email", rs.getString("email")
                        ),
                        id);

        return Response.ok(
                        result.getRows())
                .build();
    }

    @PUT
    @Path("/db/users/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(summary = "Update User Email")
    public Response updateUser(
            @PathParam("id")
            Long id,
            Map<String, Object> body) {

        String email =
                (String) body.get("email");

        SqlResult<User> result =
                mariaDbCommands.execute(
                        """
                        UPDATE users
                        SET email = ?
                        WHERE id = ?
                        """,
                        User.MAPPER,
                        email,
                        id);

        return Response.ok(
                        Map.of(
                                "rowsUpdated",
                                result.getRowsAffected()))
                .build();
    }

    @DELETE
    @Path("/db/users/{id}")
    @Operation(summary = "Delete User")
    public Response deleteUser(
            @PathParam("id")
            Long id) {

        SqlResult<User> result =
                mariaDbCommands.execute(
                        """
                        DELETE
                        FROM users
                        WHERE id = ?
                        """, User.MAPPER,
                        id);

        return Response.ok(
                        Map.of(
                                "rowsDeleted",
                                result.getRowsAffected()))
                .build();
    }

    @GET
    @Path("/db/users")
    @Operation(summary = "List Users")
    public Response listUsers() {

        SqlResult<Map<String, Object>> result =
                mariaDbCommands.execute(
                        """
                        SELECT *
                        FROM users
                        """,
                        rs -> Map.of(
                                "id", rs.getLong("id"),
                                "name", rs.getString("name"),
                                "email", rs.getString("email")
                        ));

        return Response.ok(
                        result.getRows())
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