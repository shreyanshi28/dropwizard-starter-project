Dropwizard starter project

This project demonstrates a minimal Dropwizard application (Java 17) wired to MariaDB, RabbitMQ and Aerospike and exposing a small REST API and Swagger UI.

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
- GET /api/ping -> health check
- POST /api/users -> create user {"name":"...","email":"..."}
- GET /api/users/{id} -> read user
- POST /api/rmq/publish -> publish message {"message":"..."}
- POST /api/aero/{key} -> store {"value":"..."}
- GET /api/aero/{key} -> retrieve

Swagger UI is available at http://localhost:8080/swagger (loads /openapi.json)

Notes
- Update `config.yml` with real connection details for your local Docker services. The application attempts to create the `users` table in MariaDB on startup.

