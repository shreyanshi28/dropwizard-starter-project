package org.example.wallet;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.example.db.HibernateUtil;
import org.example.db.TransactionManager;
import org.example.web.WalletResource;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.ws.rs.core.Response;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WalletResourceTest {

    private HikariDataSource dataSource;
    private SessionFactory sessionFactory;
    private TransactionManager transactionManager;
    private WalletRepository walletRepository;
    private WalletResource walletResource;

    @BeforeEach
    void setUp() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(
                "jdbc:h2:mem:wallet-test-" + UUID.randomUUID() + ";MODE=MariaDB;DB_CLOSE_DELAY=-1");
        config.setUsername("sa");
        config.setPassword("");
        config.setMaximumPoolSize(2);

        dataSource = new HikariDataSource(config);
        sessionFactory = HibernateUtil.buildSessionFactory(dataSource, Wallet.class);

        walletRepository = new WalletRepository(sessionFactory);
        transactionManager = new TransactionManager(sessionFactory);

        WalletService walletService = new WalletService(walletRepository, transactionManager);
        walletResource = new WalletResource(walletService);
    }

    @AfterEach
    void tearDown() {
        if (sessionFactory != null) {
            sessionFactory.close();
        }

        if (dataSource != null) {
            dataSource.close();
        }
    }

    @Test
    void createWalletPersistsWalletAndReturnsCreatedResponse() {
        Long walletId;

        try (Response response = walletResource.createWallet(Map.of("userId", " user-123 "))) {
            assertEquals(Response.Status.CREATED.getStatusCode(), response.getStatus());

            Map<?, ?> payload = (Map<?, ?>) response.getEntity();
            walletId = ((Number) payload.get("id")).longValue();

            assertNotNull(walletId);
            assertEquals("user-123", payload.get("userId"));
            assertEquals(0.0d, ((Number) payload.get("balance")).doubleValue());
            assertNotNull(payload.get("createdAt"));
            assertNotNull(payload.get("updatedAt"));
            assertEquals(0L, ((Number) payload.get("version")).longValue());
        }

        Wallet persisted = transactionManager.execute(() ->
                walletRepository.findById(walletId)
                        .orElseThrow(() -> new AssertionError("Wallet was not persisted")));

        assertEquals(walletId, persisted.getId());
        assertEquals("user-123", persisted.getUserId());
        assertEquals(0.0d, persisted.getBalance());

        Optional<Wallet> byUserId = transactionManager.execute(() ->
                walletRepository.findByUserId("user-123"));

        assertTrue(byUserId.isPresent());
        assertEquals(walletId, byUserId.get().getId());
    }

    @Test
    void createWalletRejectsBlankUserId() {
        try (Response response = walletResource.createWallet(Map.of("userId", "   "))) {
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
            assertEquals(Map.of("error", "userId is required"), response.getEntity());
        }

        int walletCount = transactionManager.execute(() -> walletRepository.findAll().size());
        assertEquals(0, walletCount);
    }

    @Test
    void getWalletByIdReturnsPersistedWallet() {
        Long walletId = createWallet("user-get-by-id");

        try (Response response = walletResource.getWallet(walletId)) {
            assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());

            Map<?, ?> payload = assertInstanceOf(Map.class, response.getEntity());
            assertEquals(walletId, ((Number) payload.get("id")).longValue());
            assertEquals("user-get-by-id", payload.get("userId"));
        }
    }

    @Test
    void listWalletsAndFindByUserIdUseRepositoryQueries() {
        Long firstWalletId = createWallet("user-list-1");
        Long secondWalletId = createWallet("user-list-2");

        try (Response listResponse = walletResource.listWallets()) {
            assertEquals(Response.Status.OK.getStatusCode(), listResponse.getStatus());

            List<?> payload = assertInstanceOf(List.class, listResponse.getEntity());
            assertEquals(2, payload.size());
        }

        try (Response byUserResponse = walletResource.getWalletByUserId("user-list-2")) {
            assertEquals(Response.Status.OK.getStatusCode(), byUserResponse.getStatus());

            Map<?, ?> payload = assertInstanceOf(Map.class, byUserResponse.getEntity());
            assertEquals(secondWalletId, ((Number) payload.get("id")).longValue());
            assertEquals("user-list-2", payload.get("userId"));
        }

        assertTrue(firstWalletId > 0);
    }

    @Test
    void walletLookupsReturnNotFoundWhenMissing() {
        try (Response byIdResponse = walletResource.getWallet(999L)) {
            assertEquals(Response.Status.NOT_FOUND.getStatusCode(), byIdResponse.getStatus());
            assertEquals(Map.of("error", "wallet not found"), byIdResponse.getEntity());
        }

        try (Response byUserResponse = walletResource.getWalletByUserId("missing-user")) {
            assertEquals(Response.Status.NOT_FOUND.getStatusCode(), byUserResponse.getStatus());
            assertEquals(Map.of("error", "wallet not found"), byUserResponse.getEntity());
        }
    }

    private Long createWallet(String userId) {
        try (Response response = walletResource.createWallet(Map.of("userId", userId))) {
            assertEquals(Response.Status.CREATED.getStatusCode(), response.getStatus());

            Map<?, ?> payload = assertInstanceOf(Map.class, response.getEntity());
            return ((Number) payload.get("id")).longValue();
        }
    }
}



