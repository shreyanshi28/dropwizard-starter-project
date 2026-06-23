# Transaction Management System

A fintech transaction processing system built using Java, Dropwizard, Hibernate, MariaDB, and Aerospike.

Supports account-to-account fund transfers with extensible architecture for future transaction types such as deposits, withdrawals, refunds, and reversals.

---

## Tech Stack

* Java 21
* Dropwizard
* Guice
* Hibernate / JPA
* MariaDB
* Aerospike
* Maven
* Docker

---

## Features

* Account-to-Account Transfer
* Idempotent APIs
* Double Entry Ledger
* Pessimistic Account Locking
* Validation Framework
* Extensible Transaction Strategies
* Transaction Lifecycle Management

---

## Architecture

```text
REST Resource
      |
TransactionService
      |
TransactionProcessor
      |
+-------------------------+
|                         |
Validation Chain     Strategy Factory
                          |
                    Transaction Strategy
                          |
                    Repository Layer
                          |
                     MariaDB
```

### Design Patterns

* Strategy Pattern
* Factory Pattern
* Chain of Responsibility
* Template Method
* Repository Pattern
* Dependency Injection

---

## Transaction Flow

```text
Request
   |
Idempotency Check
   |
Create Transaction
(PENDING)
   |
Lock Accounts
   |
Validate
   |
Execute Strategy
   |
Create Ledger Entries
   |
Update Balances
   |
Mark COMPLETED
   |
Commit
```

---

## Database Tables

### Accounts

Stores account information and current balance.

### Transactions

Stores transaction lifecycle and status.

### Ledger Entries

Stores immutable accounting records.

---

## Concurrency & Consistency

### Balance Protection

Uses:

```java
LockModeType.PESSIMISTIC_WRITE
```

to prevent:

* Double spending
* Lost updates
* Race conditions

### Deadlock Prevention

Accounts are always locked in sorted order.

---

## Idempotency

Request retries are handled using:

```text
requestId
```

Protection layers:

1. Aerospike Cache
2. Unique requestId constraint in MariaDB

---

## Local Setup

### Start MariaDB

```bash
docker run -d \
--name mariadb \
-e MARIADB_ROOT_PASSWORD=<PWD> \
-e MARIADB_DATABASE=demo \
-p 3306:3306 \
mariadb:11
```

### Start Aerospike

```bash
docker run -d \
--name aerospike \
-p 3000:3000 \
aerospike/aerospike-server
```

---

## Build & Run

```bash
sh run.sh build
sh run.sh run
Swagger should be available at http://localhost:8080/swagger
```


---

## Sample API

### Transfer Funds

```http
POST /transactions/transfer
```

Request

```json
{
  "requestId": "REQ-123",
  "sourceAccountId": "ACC-001",
  "destinationAccountId": "ACC-002",
  "amount": 100.00
}
```

Response

```json
{
  "transactionId": "TXN-001",
  "status": "COMPLETED",
  "message": "Transfer successful"
}
```

---
