
# CreditFlow – Credit Rating Service

## Overview

The Credit Rating Service is a core microservice of CreditFlow,
a Credit Card Application and Approval System.

It calculates customer credit scores based on annual salary,
existing credit cards and previously stored credit scores.
The service uses Apache Kafka for asynchronous communication
with other microservices.

## Features

- Automatic credit score calculation
- Existing credit score retrieval
- Salary-based credit assessment
- Existing credit card-based assessment
- REST API endpoints
- MySQL database persistence
- Kafka event-driven communication
- Dead Letter Topic (DLT)
- Retry and exception handling
- Input validation
- Structured logging
- JUnit and Mockito testing
- Docker containerization

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot 4.2.1 | Backend framework |
| Spring Data JPA | Database operations |
| Hibernate | Object-relational mapping |
| MySQL | Database |
| Apache Kafka | Event-driven communication |
| Maven | Build and dependency management |
| Lombok | Boilerplate code reduction |
| JUnit 5 | Unit testing |
| Mockito | Mocking dependencies |
| Docker | Containerization |
| Docker Compose | Container orchestration |
| Postman | REST API testing |
| Git and GitHub | Version control |

## System Architecture

```mermaid
flowchart TD
    A[Application Service - 8081]
    B[Kafka: application-submitted]
    C[Credit Rating Service - 8082]
    D[(MySQL Database)]
    E[Credit Score Strategy]
    F[Kafka: credit-score-calculated]
    G[Application Service - Card Decision]
    H[Dead Letter Topic]

    A --> B
    B --> C
    C <--> D
    C --> E
    E --> C
    C --> F
    F --> G
    C -->|Processing failure| H
```

## Credit Score Business Rules

| Condition | Credit Score |
|---|---:|
| Previously stored credit score available | Existing score |
| Two or more existing credit cards | 300 |
| Annual salary above INR 2,00,000 | 500 |
| Annual salary INR 50,000 to INR 2,00,000 | 150 |
| Annual salary below INR 50,000 | 50 |

Existing stored scores receive the highest priority,
followed by existing card count and salary-based calculation.

These thresholds follow the current project implementation
and are subject to team confirmation.

## Design Patterns

### Strategy Design Pattern

The Strategy Design Pattern separates credit score calculation
into independent strategies.

- CreditScoreStrategy
- ExistingCardsStrategy
- SalaryBasedStrategy

This improves maintainability, extensibility and separation
of business logic.

### Repository Design Pattern

CreditScoreRepository provides an abstraction between the
business logic and database operations using Spring Data JPA.

## Project Structure

```text
credit-rating-service/
├── .mvn/
├── src/
│   ├── main/
│   │   ├── java/com/creditflow/rating/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── entity/
│   │   │   ├── enums/
│   │   │   ├── exception/
│   │   │   ├── kafka/
│   │   │   │   ├── consumer/
│   │   │   │   ├── event/
│   │   │   │   └── producer/
│   │   │   ├── repository/
│   │   │   ├── service/
│   │   │   └── strategy/
│   │   └── resources/
│   │       └── application.yaml
│   └── test/
├── Dockerfile
├── .dockerignore
├── .gitignore
├── pom.xml
├── mvnw
├── mvnw.cmd
└── README.md
```

## REST API Documentation

Base URL:

http://localhost:8082

### Calculate Credit Score

**Method:** POST

**Endpoint:** `/api/v1/internal/credit-scores/calculate`

Request:

```json
{
  "customerId": "CUS1001",
  "annualSalary": 250000,
  "existingCardCount": 1
}
```

Example response:

```json
{
  "customerId": "CUS1001",
  "creditScore": 500,
  "scoreSource": "CALCULATED",
  "updatedAt": "2026-12-31T12:00:00"
}
```

### Retrieve Credit Score

**Method:** GET

**Endpoint:** `/api/v1/credit-scores/{customerId}`

Example:

```text
GET /api/v1/credit-scores/CUS1001
```

### Health Check

**Method:** GET

**Endpoint:** `/actuator/health`

## Kafka Integration

Apache Kafka enables asynchronous communication between
the Application Service and Credit Rating Service.

### Kafka Topics

| Topic | Purpose |
|---|---|
| application-submitted | Receives new applications |
| credit-score-calculated | Publishes calculated scores |
| card-decision-completed | Reserved for card decision events |
| application-submitted.DLT | Stores failed application events |

### Incoming Event

Topic: `application-submitted`

```json
{
  "applicationId": "APP1001",
  "customerId": "CUS1001",
  "annualSalary": 250000,
  "existingCardCount": 1
}
```

### Outgoing Event

Topic: `credit-score-calculated`

```json
{
  "applicationId": "APP1001",
  "customerId": "CUS1001",
  "creditScore": 500,
  "scoreSource": "CALCULATED"
}
```

### Dead Letter Topic

Invalid or failed application messages are redirected to
`application-submitted.DLT` after applicable retries.

The configured retry policy supports two retries with a
two-second interval for retryable exceptions.

This allows the service to continue processing other
applications after a message fails.

## Database Configuration

Database: `credit_rating_db`

Table: `credit_scores`

| Column | Description |
|---|---|
| id | Primary key |
| customer_id | Unique customer identifier |
| annual_salary | Customer annual salary |
| existing_card_count | Number of existing cards |
| credit_score | Stored credit score |
| score_source | Source of credit score |
| created_at | Record creation timestamp |
| updated_at | Record update timestamp |

Create the database using MySQL:

```sql
CREATE DATABASE IF NOT EXISTS credit_rating_db;
```

Hibernate creates or updates the table during application
startup in the current development configuration.

## Running Locally

### Prerequisites

- JDK 21 or compatible newer JDK
- MySQL Server
- Docker Desktop
- Git

### Clone Repository

```bash
git clone -b feature/credit-rating-kafka https://github.com/Revanth1712/Credit-Card-Application-.git
cd Credit-Card-Application-
```

### Configure Environment Variables

Windows PowerShell:

```powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new("", (Read-Host "Enter MySQL password" -AsSecureString)).Password
```

### Start Kafka

From the repository root:

```powershell
docker compose -f docker-compose.rating.yml up -d kafka
```

On a fresh Kafka volume, if the broker reports a storage
permission error, initialize volume ownership before restarting.

Create the Dead Letter Topic:

```powershell
docker exec creditflow-kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --create --if-not-exists --topic application-submitted.DLT --partitions 3 --replication-factor 1
```

### Start Credit Rating Service

```powershell
cd backend/credit-rating-service
.\mvnw.cmd spring-boot:run
```

The service runs at:

http://localhost:8082

## Running with Docker

From the repository root, configure database environment
variables and ensure MySQL is running.

```powershell
docker compose -f docker-compose.rating.yml up -d --build
```

Check running containers:

```powershell
docker compose -f docker-compose.rating.yml ps
```

View application logs:

```powershell
docker compose -f docker-compose.rating.yml logs -f credit-rating-service
```

The Dockerized service connects to MySQL on the host using
`host.docker.internal` and Kafka using `kafka:29092`.

MySQL must permit connections from the Docker environment.
A dedicated restricted database user is recommended.

Stop containers:

```powershell
docker compose -f docker-compose.rating.yml down
```

## Testing

The project includes JUnit and Mockito tests for:

- Salary-based credit score calculation
- Salary boundary conditions
- Existing credit card strategy
- New credit score calculation
- Existing credit score retrieval
- Strategy priority
- Customer not found exception
- Spring Boot application context

Run tests from the service directory:

```powershell
.\mvnw.cmd clean test
```

The Spring Boot context test requires MySQL and Kafka
to be available with valid environment configuration.

## Microservice Ports

| Service | Port |
|---|---:|
| API Gateway | 8080 |
| Application Service | 8081 |
| Credit Rating Service | 8082 |
| Card Activation Service | 8083 |
| PIN Setup Service | 8084 |
| Apache Kafka | 9092 |
| MySQL | 3306 |

## Security and Development Notes

- Database credentials are supplied through environment variables.
- Input validation is implemented using Jakarta Validation.
- Sensitive information should not be included in application logs.
- Docker runs the application as a non-root user.
- REST endpoints require appropriate authentication and
  authorization before production deployment.
- Kafka authentication, encryption and stronger event
  delivery guarantees are future production improvements.

## Developer Contribution

**Developer:** G. Raja Siddartha Reddy

**Role:** Member 3 – Credit Rating Service and Kafka

Responsibilities:

- Credit Rating microservice development
- Credit score business logic
- Strategy and Repository design patterns
- REST API implementation
- MySQL integration
- Kafka producer and consumer implementation
- Dead Letter Topic and retry handling
- Unit testing
- Docker containerization
- Microservice integration support

## GitHub Branch

`feature/credit-rating-kafka`

## Project

CreditFlow – Credit Card Application and Approval System

Developed as part of the HCLTech Training Hackathon.
