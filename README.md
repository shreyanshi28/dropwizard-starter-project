Dropwizard starter project

This project demonstrates a minimal Dropwizard application (Java 17) wired to MariaDB, RabbitMQ and Aerospike and exposing a small REST API and Swagger UI. Database persistence uses Hibernate-backed repositories, with wallets exposed through a dedicated resource.

Prerequisites
- Java 17
- Maven
- Local docker services (MariaDB, RabbitMQ, Aerospike) running on default ports. The provided `config.yml` uses dummy credentials; update as needed.

Run

Build:
```shell
mvn clean package -DskipTests
```

Run the server using the provided `config.yml`:
```shell
java -jar target/dropwizard-starter-project-1.0-SNAPSHOT.jar server config.yml
```

Endpoints
- GET /demo/ping -> health check
- POST /wallets -> create wallet {"userId":"..."}
- GET /wallets -> list wallets
- GET /wallets/{id} -> fetch wallet by id
- GET /wallets/by-user/{userId} -> fetch wallet by user id
- POST /demo/rmq/publish -> publish a sample message payload
- POST /demo/cache/users/{id} -> store a cache document
- GET /demo/cache/users/{id} -> retrieve a cache document

Swagger UI is available at http://localhost:8080/swagger (loads /openapi.json)

Notes
- Update `config.yml` with real connection details for your local Docker services. The application attempts to create the `wallets` table in MariaDB on startup.

