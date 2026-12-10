# Fulfilment and Warehouse Management API

A Java-based REST API assignment for managing products, stores, warehouses, and fulfilment assignments. The application is built with Quarkus and uses PostgreSQL for persistence.

## Contents

- [Overview](#overview)
- [Technology stack](#technology-stack)
- [Architecture](#architecture)
- [Prerequisites](#prerequisites)
- [Run locally](#run-locally)
- [Run tests and generate coverage](#run-tests-and-generate-coverage)
- [REST API](#rest-api)
- [Business rules](#business-rules)
- [Continuous integration](#continuous-integration)
- [Project structure](#project-structure)

## Overview

The application exposes REST endpoints for:

- Creating, retrieving, updating, and deleting products.
- Creating, retrieving, updating, and deleting stores.
- Creating, retrieving, replacing, and archiving warehouse units.
- Assigning products and stores to fulfilment warehouses.

The original assignment brief and domain information are available in `java-assignment/CODE_ASSIGNMENT.md`, `java-assignment/BRIEFING.md`, and `java-assignment/QUESTIONS.md`.

## Technology stack

- Java 17+
- Quarkus 3.13.3
- Quarkus REST with Jackson
- Hibernate ORM with Panache
- PostgreSQL
- Maven Wrapper
- JUnit 5, Quarkus Test, and REST Assured
- JaCoCo for test coverage
- GitHub Actions for CI

## Architecture

The Fulfilment feature is organized using Hexagonal Architecture:

- **Inbound adapter:** `fulfilment/adapter/in/rest` receives HTTP requests.
- **Application layer:** `fulfilment/application` coordinates the use case.
- **Domain layer:** `fulfilment/domain/model`, `port`, and `validator` contain domain data, persistence contracts, and business validation.
- **Outbound adapter:** `fulfilment/adapter/out/persistence` implements the persistence port with Panache/JPA.

Warehouse validation is isolated in `warehouses/domain/validator/WarehouseValidator`. Fulfilment assignment rules are isolated in `fulfilment/domain/validator/FulfilmentAssignmentValidator`.

### Store synchronization after database commit

Store create, update, patch, and delete operations publish a `StoreChangedEvent` within the transaction. `StoreLegacySyncObserver` observes the event during `TransactionPhase.AFTER_SUCCESS`, so the legacy gateway is invoked only after a successful database commit.

`LegacyStoreManagerGateway` is currently a local stand-in for the downstream legacy integration. Replace its file-based implementation with the actual legacy API/client when integration credentials and endpoint details are available. A durable outbox and retry policy are recommended if guaranteed delivery across process failures is required.

## Prerequisites

- JDK 17 or later
- Docker Desktop or another working Docker Engine (used by Quarkus Dev Services to start PostgreSQL in development and test mode)
- Git

Verify the installations:

```bash
java -version
docker --version
docker info
```

## Run locally

Open a terminal at the repository root, then:

```bash
cd java-assignment
./mvnw quarkus:dev
```

Quarkus development mode starts the application at `http://localhost:8080`.

In dev/test mode, Quarkus Dev Services can start PostgreSQL automatically when Docker is available.

To build the application:

```bash
./mvnw clean package
```

To run the packaged JVM application:

```bash
java -jar target/quarkus-app/quarkus-run.jar
```

The `%prod` datasource settings are in `java-assignment/src/main/resources/application.properties`. They currently point to PostgreSQL at `localhost:15432` with the configured assignment credentials; adjust these settings for your deployment environment. Do not use the sample credentials for a production deployment.

## Run tests and generate coverage

From the repository root:

```bash
cd java-assignment
./mvnw clean test
```

Run the full verification lifecycle, including the JaCoCo report and configured coverage check:

```bash
./mvnw clean verify
```

The HTML coverage report is generated at:

```text
java-assignment/target/site/jacoco/index.html
```

The Maven JaCoCo check is configured to enforce a minimum **80% line coverage** at bundle level. The report also displays instruction and branch coverage. Test execution requires a working Docker environment when Quarkus Dev Services starts the PostgreSQL test database.

## REST API

The API is served from `http://localhost:8080`.

### Products

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/product` | List products |
| GET | `/product/{id}` | Get a product |
| POST | `/product` | Create a product |
| PUT | `/product/{id}` | Update a product |
| DELETE | `/product/{id}` | Delete a product |

Example create request:

```json
{
  "name": "Coffee",
  "description": "Ground coffee",
  "price": 8.50,
  "stock": 100
}
```

### Stores

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/store` | List stores |
| GET | `/store/{id}` | Get a store |
| POST | `/store` | Create a store |
| PUT | `/store/{id}` | Replace store fields |
| PATCH | `/store/{id}` | Update supplied store fields |
| DELETE | `/store/{id}` | Delete a store |

Example create request:

```json
{
  "name": "Amsterdam Store",
  "quantityProductsInStock": 25
}
```

### Warehouses

The warehouse contract is defined in `java-assignment/src/main/resources/openapi/warehouse-openapi.yaml`.

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/warehouse` | List warehouse units |
| POST | `/warehouse` | Create a warehouse unit |
| GET | `/warehouse/{id}` | Retrieve a warehouse by database ID or business unit code |
| DELETE | `/warehouse/{id}` | Archive a warehouse |
| POST | `/warehouse/{businessUnitCode}/replacement` | Replace the active warehouse |

Example create/replace request:

```json
{
  "businessUnitCode": "MWH.001",
  "location": "AMSTERDAM-001",
  "capacity": 100,
  "stock": 50
}
```

### Fulfilment assignments

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/fulfilment` | Assign a product and store to a warehouse |
| GET | `/fulfilment/store/{storeId}` | List fulfilment assignments for a store |

Example assignment request:

```json
{
  "productId": 1,
  "storeId": 1,
  "businessUnitCode": "MWH.001"
}
```

## Business rules

### Warehouse

- A business unit code must be unique among active warehouses.
- The warehouse location must be valid.
- The location's maximum number of warehouses cannot be exceeded.
- Warehouse capacity cannot exceed the location's maximum capacity.
- Stock cannot be negative or exceed warehouse capacity.
- When replacing a warehouse, the replacement must remain at the same location, accommodate the existing stock, and preserve the existing stock quantity.

### Fulfilment

- A product can be assigned to a maximum of **2 distinct warehouses per store**.
- A store can be assigned a maximum of **3 distinct warehouses**.
- A warehouse can contain a maximum of **5 distinct product types**.
- Duplicate product/store/warehouse assignments are rejected.

## Continuous integration

The GitHub Actions workflow is located at `.github/workflows/ci.yml`.

It runs on pushes and pull requests targeting `main`. The workflow checks out the repository, sets up Java, runs `./mvnw clean verify` from `java-assignment`, and uploads the JaCoCo HTML report and Maven test reports as workflow artifacts.

Open the repository's **Actions** tab to inspect workflow runs and download the generated artifacts.

## Project structure

```text
.
├── .github/
│   └── workflows/
│       └── ci.yml
├── README.md
└── java-assignment/
    ├── src/
    │   ├── main/
    │   │   ├── java/com/fulfilment/application/monolith/
    │   │   └── resources/
    │   └── test/
    ├── CODE_ASSIGNMENT.md
    ├── BRIEFING.md
    ├── QUESTIONS.md
    ├── pom.xml
    └── mvnw
```