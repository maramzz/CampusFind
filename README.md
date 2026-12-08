# CampusFind

**A Microservices-Based Lost and Found Management System**

CampusFind is a university-oriented lost and found management system designed to centralize lost and found item records and simplify the claim process.

The backend is built with **Spring Boot and Spring Cloud**, following a microservices architecture. It uses PostgreSQL and MongoDB for data persistence and provides service discovery, centralized configuration, inter-service communication, and API routing.

---

## Table of Contents

- [Project Overview](#project-overview)
- [Architecture](#architecture)
- [Technologies](#technologies)
- [Microservices](#microservices)
- [Main Features](#main-features)
- [Inter-Service Communication](#inter-service-communication)
- [Database Design](#database-design)
- [API Documentation](#api-documentation)
- [Running the Project Locally](#running-the-project-locally)
- [Project Structure](#project-structure)
- [Current Development Status](#current-development-status)

## Project Overview

CampusFind aims to provide a centralized solution for managing lost and found items within a university environment.

The system separates its main responsibilities into two business microservices:

- **Item Service:** Manages lost and found items.
- **Claim Service:** Handles student claims associated with existing items.

The application also includes three infrastructure services to manage configuration, service discovery, and API routing.

## Architecture

The backend consists of five Spring Boot microservices.

| Service | Responsibility | Port |
|---|---|---:|
| Config Server | Centralized configuration management | 8888 |
| Eureka Server | Service registration and discovery | 8761 |
| API Gateway | Centralized API entry point and routing | 8099 |
| Item Service | Item management | 8089 |
| Claim Service | Claim management | 8090 |

### Architecture Diagram

```mermaid
flowchart TB
    Client[Client / API Consumer]
    Gateway[API Gateway]
    
    Item[Item Service]
    Claim[Claim Service]
    
    PostgreSQL[(PostgreSQL)]
    MongoDB[(MongoDB)]
    
    Eureka[Eureka Server]
    Config[Config Server]
    Git[Git Configuration Repository]

    Client --> Gateway

    Gateway --> Item
    Gateway --> Claim

    Item --> PostgreSQL
    Claim --> MongoDB

    Claim -->|OpenFeign| Item

    Item -.-> Eureka
    Claim -.-> Eureka
    Gateway -.-> Eureka

    Config <--> Git
    Item -.-> Config
    Claim -.-> Config
    Gateway -.-> Config
    Eureka -.-> Config
```

Each microservice has a specific responsibility and manages its own business logic and data.

## Technologies

### Backend
- Java 17
- Spring Boot
- Spring Cloud
- Spring Web / REST APIs
- Spring Data JPA
- Spring Data MongoDB
- Spring Cloud OpenFeign
- Spring Cloud Netflix Eureka
- Spring Cloud Config
- Spring Cloud Gateway
- Hibernate

### Databases
- PostgreSQL
- MongoDB

### API Documentation and Testing
- Swagger UI
- OpenAPI
- Postman

### Development and Version Control
- Git
- GitHub
- Maven
- Spring Tool Suite
- IntelliJ IDEA

### Containerization
- Docker
- Docker Compose

## Microservices

### 1. Item Service

Responsible for managing lost and found items.

**Database:** PostgreSQL

**Main responsibilities:**
- Create new items.
- Retrieve all items.
- Retrieve an item by its identifier.
- Search items by title.
- Filter items by type, category, or status.
- Update existing items.
- Delete items.
- Validate item information.

**Main endpoints:**

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/items` | Create an item |
| GET | `/api/items` | Retrieve all items |
| GET | `/api/items/{id}` | Retrieve an item by ID |
| GET | `/api/items/type/{type}` | Filter items by type |
| GET | `/api/items/category/{category}` | Filter items by category |
| GET | `/api/items/status/{status}` | Filter items by status |
| GET | `/api/items/search?title={title}` | Search by title |
| GET | `/api/items/filter` | Filter by multiple criteria |
| PUT | `/api/items/{id}` | Update an item |
| DELETE | `/api/items/{id}` | Delete an item |

### 2. Claim Service

Responsible for managing claims submitted by students to recover items.

**Database:** MongoDB

**Main responsibilities:**
- Submit a new claim.
- Retrieve all claims.
- Retrieve a claim by its identifier.
- Retrieve claims associated with an item.
- Retrieve claims submitted by a student.
- Update a claim's status.
- Delete a claim.
- Verify the existence of the associated item through Item Service.

**Main endpoints:**

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/claims` | Create a claim |
| GET | `/api/claims` | Retrieve all claims |
| GET | `/api/claims/{id}` | Retrieve a claim by ID |
| GET | `/api/claims/item/{itemId}` | Retrieve claims for an item |
| GET | `/api/claims/student?email={email}` | Retrieve claims by student |
| PUT | `/api/claims/{id}/status?status={status}` | Update claim status |
| DELETE | `/api/claims/{id}` | Delete a claim |

### 3. Eureka Server

Provides service registration and discovery.

The business services and API Gateway register with Eureka, allowing the applications to discover one another through logical service names instead of relying entirely on fixed IP addresses.

### 4. Config Server

Centralizes application configuration using a Git repository.

Configuration files are maintained separately for the different services, making configuration management easier and reducing duplication.

### 5. API Gateway

Acts as the main entry point for client requests.

It uses service discovery and routing rules to forward requests to the appropriate business microservice.

Configured routes:

| Route | Destination |
|---|---|
| `/api/items/**` | `lb://ITEM-SERVICE` |
| `/api/claims/**` | `lb://CLAIM-SERVICE` |

## Main Features

- Complete CRUD operations for items.
- Item search and filtering.
- Claim submission and management.
- Claim status updates.
- Validation of item information.
- Verification of item existence before claim creation.
- Custom exception handling.
- Centralized configuration through Spring Cloud Config.
- Service registration and discovery through Eureka.
- Inter-service REST communication using OpenFeign.
- Centralized API routing through Spring Cloud Gateway.
- Interactive API documentation through Swagger UI.

## Inter-Service Communication

CampusFind uses **Spring Cloud OpenFeign** to enable communication between Claim Service and Item Service.

When a student submits a claim, Claim Service contacts Item Service to verify that the referenced item exists.

The process is as follows:

1. A claim request is received by Claim Service.
2. Claim Service extracts the associated item identifier.
3. OpenFeign sends a request to Item Service.
4. Item Service checks whether the item exists.
5. If the item exists, Claim Service proceeds with saving the claim in MongoDB.
6. If the item does not exist, an appropriate exception is raised and the claim is not created.

This approach avoids direct database access between microservices and preserves service independence.

## Database Design

CampusFind uses a polyglot persistence approach, meaning that different database technologies are selected according to each service's requirements.

### PostgreSQL — Item Service

A relational database used to store item information.

Database name: `campusfind_items`

### MongoDB — Claim Service

A NoSQL document database used to store claim information.

Database name: `campusfind_claims`

Collection: `claims`

Each claim references an item through its identifier rather than storing the complete item record. Item information remains managed by Item Service.

## API Documentation

Both business microservices provide interactive API documentation through Swagger UI.

| Service | Swagger UI |
|---|---|
| Item Service | `http://localhost:8089/swagger-ui/index.html` |
| Claim Service | `http://localhost:8090/swagger-ui/index.html` |

Swagger UI allows developers to inspect available endpoints, understand request parameters, and execute API requests directly from the browser.

## Running the Project Locally

### Prerequisites

Make sure the following tools are installed:

- Java 17
- Maven
- PostgreSQL
- MongoDB
- Git

### 1. Clone the Repository

```bash
git clone <(https://github.com/maramzz/CampusFind)>
cd CampusFind
```

### 2. Configure the Databases

Create the PostgreSQL database:

```sql
CREATE DATABASE campusfind_items;
```

Configure MongoDB to use:

```text
Database: campusfind_claims
Collection: claims
```

Update database connection properties and credentials according to your local environment.

For Item Service, configure the following environment variables:

```text
DB_USER=your_database_username
DB_PASSWORD=your_database_password
```

### 3. Configure the Git Configuration Repository

Config Server uses a local Git repository containing the service configuration files.

Make sure its location is correctly configured in the Config Server application properties.

The repository contains configuration files such as:

```text
item-service.properties
claim-service.properties
api-gateway.properties
eureka-server.properties
```

### 4. Start the Services

Start the services in the following order:

1. Config Server
2. Eureka Server
3. Item Service
4. Claim Service
5. API Gateway

Each service can be started from its own project directory using Maven:

```bash
mvn spring-boot:run
```

Alternatively, use the Maven wrapper included in each project:

```bash
./mvnw spring-boot:run
```

On Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

### 5. Access the Services

| Component | URL |
|---|---|
| Config Server | `http://localhost:8888` |
| Eureka Dashboard | `http://localhost:8761` |
| API Gateway | `http://localhost:8099` |
| Item Service | `http://localhost:8089` |
| Claim Service | `http://localhost:8090` |

API requests can be sent directly to the business services or through the API Gateway.

For example:

```http
GET http://localhost:8099/api/items
GET http://localhost:8099/api/claims
```

## Project Structure

```text
CampusFind/
│
├── backend/
│   │
│   ├── config-server/
│   │
│   ├── eureka-server/
│   │
│   ├── api-gateway/
│   │
│   ├── item-service/
│   │
│   └── claim-service/
│
├── backups/
│
└── docker-compose.yml
```

Each business service follows a layered structure separating its controllers, services, repositories, models, and exception handling components.

## Current Development Status

| Component | Status |
|---|---|
| Item Service | Implemented and tested |
| Claim Service | Implemented and tested |
| PostgreSQL integration | Configured and tested |
| MongoDB integration | Configured and tested |
| OpenFeign communication | Implemented and tested |
| Eureka service discovery | Configured and tested |
| Centralized configuration | Configured and tested |
| API Gateway routing | Configured and tested |
| Custom exception handling | Implemented |
| Swagger / OpenAPI | Configured |
| Database test data | Available |
| Dockerfiles | Created |
| Docker Compose | Prepared; container build and deployment still require validation |

---

**CampusFind**  
A university lost and found management system built with Spring Boot, Spring Cloud, PostgreSQL, and MongoDB.
