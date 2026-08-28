# Hotel Booking REST API

A distributed hotel booking system built with Java and Spring Boot.

The application is composed of an **agency service** that aggregates offers from two independent **hotel services** through REST APIs. It supports offer consultation, agency pricing, configurable hotel locations, and in-memory reservation management with double-booking protection.

## Overview

The project demonstrates several backend and distributed-system concepts:

- REST communication between independent Spring Boot applications
- Maven multi-module project organization
- Aggregation of data from multiple remote services
- Externalized service configuration
- Request validation and explicit HTTP status handling
- Stateful in-memory reservations
- Protection against duplicate reservations
- Configurable city-based offer filtering
- Monetary calculations with `BigDecimal`
- Unit and Spring context testing
- Structured application logging with SLF4J

## Architecture

~~~mermaid
flowchart LR
    Client[Client] --> Agency["Agency Service<br/>localhost:8080"]

    Agency --> Imperator["Hotel Imperator Service<br/>localhost:8081"]
    Agency --> Pullman["Hotel Pullman Service<br/>localhost:8082"]
~~~

The client communicates with the agency service.

The agency then queries both hotel services, aggregates their available offers, applies agency-specific pricing when applicable, and forwards reservation requests to the corresponding hotel service.

## Services

| Service | Default port | Responsibility |
| --- | ---: | --- |
| Agency Service | `8080` | Aggregates hotel offers and handles client-facing reservations |
| Hotel Imperator Service | `8081` | Exposes Imperator offers and manages their reservation state |
| Hotel Pullman Service | `8082` | Exposes Pullman offers and manages their reservation state |

## Tech Stack

- **Java 21**
- **Spring Boot 4.0.1**
- **Spring Web MVC**
- **Maven**
- **JUnit 5**
- **Mockito**
- **SLF4J**
- **REST / HTTP**
- **BigDecimal**

## Project Structure

~~~text
hotel-booking-rest-api-spring-boot/
├── agency-service/
│   └── src/
│       ├── main/
│       │   ├── java/com/agence/
│       │   │   ├── config/
│       │   │   ├── controller/
│       │   │   ├── model/
│       │   │   └── service/
│       │   └── resources/
│       └── test/
│
├── hotel-imperator-service/
│   └── src/
│       ├── main/
│       │   ├── java/com/hotel/
│       │   │   ├── controller/
│       │   │   ├── model/
│       │   │   └── service/
│       │   └── resources/
│       └── test/
│
├── hotel-pullman-service/
│   └── src/
│       ├── main/
│       │   ├── java/com/hotel/
│       │   │   ├── controller/
│       │   │   ├── model/
│       │   │   └── service/
│       │   └── resources/
│       └── test/
│
├── pom.xml
├── mvnw
└── mvnw.cmd
~~~

The root Maven project acts as an aggregator for the three executable Spring Boot modules.

## API Endpoints

### Agency Service

Base URL:

~~~text
http://localhost:8080/agence
~~~

#### Consult hotel offers

~~~http
GET /agence/consultation
~~~

Query parameters:

| Parameter | Type | Description |
| --- | --- | --- |
| `ville` | String | Requested city |
| `dateArrivee` | ISO date | Arrival date |
| `dateDepart` | ISO date | Departure date |
| `nbPersonnes` | Integer | Number of guests |
| `idAgence` | String | Agency identifier |

The agency queries both hotel services and combines the available offers.

The demonstration agency identifier `AG001` receives a **10% discount** on returned prices.

#### Reserve an offer

~~~http
POST /agence/reservation
~~~

Query parameter:

~~~text
idOffre
~~~

The agency forwards the reservation request to the hotel services and translates the result into an appropriate HTTP response.

---

### Hotel Services

Base URLs:

~~~text
http://localhost:8081/hotel
http://localhost:8082/hotel
~~~

#### Consult offers

~~~http
GET /hotel/consultation
~~~

Query parameters:

- `ville`
- `dateArrivee`
- `dateDepart`
- `nbPersonnes`

Offers are filtered according to:

- configured hotel city
- requested dates
- required capacity
- current reservation state

#### Reserve an offer

~~~http
POST /hotel/reservation?idOffre=<offer-id>
~~~

A successful reservation marks the offer as reserved in memory.

Trying to reserve the same offer again results in an HTTP `409 Conflict`.

## HTTP Status Codes

### Consultation

| Status | Meaning |
| --- | --- |
| `200 OK` | Valid consultation request |
| `400 Bad Request` | Invalid dates, blank city or agency identifier, or non-positive number of guests |

### Reservation

| Status | Meaning |
| --- | --- |
| `200 OK` | Reservation completed |
| `400 Bad Request` | Blank offer identifier |
| `404 Not Found` | Offer identifier does not exist |
| `409 Conflict` | Offer has already been reserved |
| `503 Service Unavailable` | A required hotel service cannot be reached by the agency |

## Business Workflow

A typical consultation follows this sequence:

1. The client sends a consultation request to the agency.
2. The agency calls Hotel Imperator and Hotel Pullman through REST.
3. Each hotel filters its offers according to city, dates, capacity, and reservation state.
4. The agency combines the results.
5. If the client uses agency identifier `AG001`, a 10% partner discount is applied.
6. The combined offers are returned to the client.

For reservations:

1. The client sends an offer identifier to the agency.
2. The agency forwards the request to the hotel services.
3. The owning hotel atomically marks the offer as reserved.
4. The reserved offer is no longer returned by subsequent consultations.
5. A second reservation attempt returns `409 Conflict`.

## Monetary Values

Prices are represented with Java `BigDecimal` instead of floating-point types.

This avoids binary floating-point precision issues when manipulating monetary values.

For example, the partner rate is represented as:

~~~java
new BigDecimal("0.90")
~~~

and discounted prices are rounded to two decimal places.

## Configuration

### Agency Service

Default configuration:

~~~properties
spring.application.name=agency-service
server.port=8080

hotels.imperator.base-url=${HOTEL_IMPERATOR_URL:http://localhost:8081/hotel}
hotels.pullman.base-url=${HOTEL_PULLMAN_URL:http://localhost:8082/hotel}
~~~

The hotel service URLs can therefore be overridden with:

~~~text
HOTEL_IMPERATOR_URL
HOTEL_PULLMAN_URL
~~~

### Hotel Imperator

~~~properties
spring.application.name=hotel-imperator-service
server.port=8081

hotel.city=${HOTEL_IMPERATOR_CITY:Montpellier}
~~~

### Hotel Pullman

~~~properties
spring.application.name=hotel-pullman-service
server.port=8082

hotel.city=${HOTEL_PULLMAN_CITY:Montpellier}
~~~

Hotel cities can be overridden with:

~~~text
HOTEL_IMPERATOR_CITY
HOTEL_PULLMAN_CITY
~~~

## Running the Project

### Prerequisites

- Java 21
- No global Maven installation is required because the Maven Wrapper is included.

Verify Java:

~~~bash
java -version
~~~

### Build and test

From the project root:

~~~bash
./mvnw clean test
~~~

Package all three services:

~~~bash
./mvnw clean package
~~~

### Start the services

Open three terminals.

#### Hotel Imperator

~~~bash
java -jar hotel-imperator-service/target/hotel-imperator-service-1.0.0-SNAPSHOT.jar
~~~

#### Hotel Pullman

~~~bash
java -jar hotel-pullman-service/target/hotel-pullman-service-1.0.0-SNAPSHOT.jar
~~~

#### Agency

~~~bash
java -jar agency-service/target/agency-service-1.0.0-SNAPSHOT.jar
~~~

The services will then be available on ports `8080`, `8081`, and `8082`.

## Example Requests

### Consult all available offers

~~~bash
curl --get \
  'http://localhost:8080/agence/consultation' \
  --data-urlencode 'ville=Montpellier' \
  --data-urlencode 'dateArrivee=2030-01-02' \
  --data-urlencode 'dateDepart=2030-01-05' \
  --data-urlencode 'nbPersonnes=2' \
  --data-urlencode 'idAgence=AG001'
~~~

With the partner agency identifier `AG001`, the demonstration prices are:

| Offer | Standard price | Partner price |
| --- | ---: | ---: |
| `Imperator-101` | 120.00 | 108.00 |
| `Imperator-102` | 150.00 | 135.00 |
| `Pullman-201` | 90.00 | 81.00 |
| `Pullman-202` | 110.00 | 99.00 |

### Reserve an Imperator offer

~~~bash
curl \
  -X POST \
  --get \
  'http://localhost:8080/agence/reservation' \
  --data-urlencode 'idOffre=Imperator-101'
~~~

The first request returns:

~~~text
200 OK
~~~

Repeating the same request returns:

~~~text
409 Conflict
~~~

The reserved offer is no longer included in subsequent consultation results.

## Testing

The project currently contains **35 JUnit test methods** across the three modules.

The test suite covers areas including:

- Spring application context loading
- controller request validation
- HTTP response mapping
- valid and invalid reservation scenarios
- duplicate reservation handling
- hotel offer availability
- city filtering
- reservation state changes

Run all tests with:

~~~bash
./mvnw clean test
~~~

The complete Maven reactor builds and tests all three services from the root project.

## Design Decisions

### Multi-module Maven structure

The original applications are organized under one Maven parent project while remaining independent Spring Boot services.

This provides a single build entry point without merging the service boundaries.

### Externalized service locations

The agency does not hard-code hotel URLs in Java source code.

Default local URLs are provided through configuration and can be overridden using environment variables.

### In-memory reservation state

Reservations are deliberately stored in memory for this educational project.

A concurrent set is used to atomically register reserved offer identifiers and prevent two successful reservations of the same offer within a running service instance.

### Partial hotel-service availability

During consultation, failure of one hotel service does not prevent the agency from returning offers received from another available hotel.

Service communication failures are logged using SLF4J.

### BigDecimal for money

All prices and discounts use `BigDecimal`, avoiding floating-point arithmetic for monetary values.

## Current Limitations

This project is designed as a backend and distributed-architecture demonstration rather than a production booking platform.

Current limitations include:

- reservation state is stored only in memory
- reservations are lost when a hotel service restarts
- hotel offers are demonstration data defined in the application
- the available date range is fixed for the demonstration dataset
- there is no database
- there is no authentication or authorization
- there is no production-grade service discovery or distributed transaction management

These constraints keep the project focused on REST communication, service boundaries, request handling, and distributed application behavior.

## Academic Context

This project originated as an academic exercise focused on **distributed software architectures and REST services**.

The portfolio version was subsequently reorganized and strengthened while preserving the original educational scope. Improvements include:

- a clean Maven multi-module structure
- externalized service configuration
- explicit HTTP status handling
- controller and business-logic tests
- configurable city filtering
- stateful in-memory reservation handling
- duplicate-reservation protection
- structured logging
- `BigDecimal` monetary values
- end-to-end validation of communication between the three services

The objective is to demonstrate the evolution of a university REST project into a cleaner, testable, and more maintainable backend application.
