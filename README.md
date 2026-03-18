# Banking Microservices Platform

A comprehensive, production-ready microservices-based banking application built with Java Spring Boot and Spring Cloud ecosystem.

## Table of Contents
- [Project Overview](#project-overview)
- [Architecture](#architecture)
- [Technology Stack](#technology-stack)
- [Service Overview](#service-overview)
- [Getting Started](#getting-started)
- [Service Details](#service-details)
- [API Endpoints](#api-endpoints)
- [Security Implementation](#security-implementation)
- [Database Configuration](#database-configuration)
- [Deployment](#deployment)
- [Development Guide](#development-guide)
- [Implementation Phases](#implementation-phases)

---

## Project Overview

This is a full-featured banking platform consisting of multiple microservices that work together to provide comprehensive banking services including:
- Customer account management
- Financial transactions
- Loan processing
- Card management
- Notifications
- Currency exchange
- Audit logging
- Administrative functions

### Goals
- High availability and scalability
- Fault tolerance with circuit breakers
- Distributed tracing for debugging
- Secure authentication and authorization
- Event-driven architecture for async processing

---

## Architecture

### System Architecture Diagram

```
                                    ┌─────────────────┐
                                    │   API Gateway   │
                                    │    (Port 8080)  │
                                    └────────┬────────┘
                                             │
              ┌──────────────────────────────┼──────────────────────────────┐
              │                              │                              │
              ▼                              ▼                              ▼
┌─────────────────────┐     ┌─────────────────────┐     ┌─────────────────────┐
│  Discovery Service  │     │   Config Server     │     │    Kafka Cluster    │
│   (Eureka 8761)    │     │    (Port 8888)      │     │    (Port 9092)      │
└─────────────────────┘     └─────────────────────┘     └─────────────────────┘

    ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐
    │  User    │ │ Account  │ │Transaction│ │  Loan   │ │   Card   │
    │ Service  │ │ Service  │ │ Service   │ │ Service  │ │ Service  │
    │(8083)    │ │ (8081)   │ │  (8082)  │ │ (8084)  │ │ (8085)   │
    └──────────┘ └──────────┘ └──────────┘ └──────────┘ └──────────┘

    ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐
    │Notifica- │ │Statement │ │ Exchange │ │  Audit   │ │  Admin   │
    │  tion    │ │ Service  │ │ Service  │ │ Service  │ │ Service  │
    │(8086)    │ │ (8087)   │ │ (8088)   │ │ (8089)   │ │ (8090)   │
    └──────────┘ └──────────┘ └──────────┘ └──────────┘ └──────────┘
              │
              ▼
    ┌─────────────────────┐
    │   PostgreSQL DB     │
    │   (Port 5432)       │
    └─────────────────────┘
```

---

## Technology Stack

| Category | Technology | Version |
|----------|------------|---------|
| Framework | Spring Boot | 3.3.2 |
| Cloud | Spring Cloud | 2023.0.3 |
| Service Discovery | Netflix Eureka | - |
| API Gateway | Spring Cloud Gateway | - |
| Configuration | Spring Cloud Config | - |
| Database | PostgreSQL | 16 |
| Cache | Redis | 7 |
| Messaging | Apache Kafka | 7.5.0 |
| Security | Spring Security + JWT | - |
| Circuit Breaker | Resilience4j | 2.2.0 |
| Distributed Tracing | Spring Cloud Sleuth + Zipkin | - |
| Build Tool | Maven | 3.9.x |
| Java Version | JDK | 17 |
| Container | Docker | - |

---

## Service Overview

### 1. API Gateway (`api-gateway`)
- **Port**: 8080
- **Purpose**: Central entry point for all client requests
- **Features**:
  - Request routing
  - Load balancing
  - Rate limiting
  - CORS configuration
  - Authentication validation

### 2. Discovery Service (`discovery-service`)
- **Port**: 8761
- **Purpose**: Service registration and discovery
- **Technology**: Netflix Eureka Server

### 3. Config Server (`config-server`)
- **Port**: 8888
- **Purpose**: Centralized configuration management
- **Features**:
  - Git-based configuration storage
  - Environment-specific configurations

### 4. User Service (`user-service`)
- **Port**: 8083
- **Purpose**: Customer registration and authentication
- **Status**: ✅ Implemented
- **Features**:
  - User registration
  - JWT token generation
  - Login/logout
  - Profile management

### 5. Account Service (`account-service`)
- **Port**: 8081
- **Purpose**: Customer account management
- **Status**: ✅ Implemented
- **Features**:
  - Account creation (Savings, Checking, Fixed Deposit, Current)
  - Balance tracking
  - Deposits and withdrawals
  - Account status management

### 6. Transaction Service (`transaction-service`)
- **Port**: 8082
- **Purpose**: Financial transaction processing
- **Status**: ✅ Implemented
- **Features**:
  - Transaction creation
  - Transaction history
  - Transaction types (Deposit, Withdrawal, Transfer, Payment)

### 7. Loan Service (`loan-service`)
- **Port**: 8084
- **Purpose**: Loan processing and management
- **Status**: 🟡 Basic Structure
- **Features** (TODO):
  - Personal loans
  - Home loans
  - Car loans
  - EMI calculations
  - Repayment schedules

### 8. Card Service (`card-service`)
- **Port**: 8085
- **Purpose**: Debit and credit card management
- **Status**: 🟡 Basic Structure
- **Features** (TODO):
  - Card issuance
  - Card activation
  - Card blocking
  - Transaction history

### 9. Notification Service (`notification-service`)
- **Port**: 8086
- **Purpose**: Send alerts via email, SMS, push
- **Status**: 🟡 Basic Structure
- **Features** (TODO):
  - Transaction notifications
  - Account alerts
  - Marketing messages

### 10. Account Statement Service (`account-statement-service`)
- **Port**: 8087
- **Purpose**: Generate and deliver account statements
- **Status**: 🟡 Basic Structure
- **Features** (TODO):
  - Monthly statements
  - Transaction history
  - PDF generation

### 11. Currency Exchange Service (`currency-exchange-service`)
- **Port**: 8088
- **Purpose**: Real-time currency conversion
- **Status**: 🟡 Basic Structure
- **Features** (TODO):
  - Live exchange rates
  - Currency conversion
  - FX operations

### 12. Audit Service (`audit-service`)
- **Port**: 8089
- **Purpose**: Compliance logging and tracking
- **Status**: 🟡 Basic Structure
- **Features** (TODO):
  - Operation logging
  - Audit trails
  - Compliance reports

### 13. Admin Service (`admin-service`)
- **Port**: 8090
- **Purpose**: Administrative functions
- **Status**: 🟡 Basic Structure
- **Features** (TODO):
  - Customer management
  - Service configuration
  - Reporting

---

## Service Communication

| Service | Communicates With | Protocol | Purpose |
|---------|-------------------|----------|---------|
| API Gateway | All services | HTTP/REST | Request routing |
| User Service | Account Service | REST | Account linking |
| Account Service | Transaction Service | REST/Kafka | Balance updates |
| Transaction Service | Account Service | REST | Balance verification |
| Transaction Service | Notification Service | Kafka | Transaction alerts |
| Transaction Service | Audit Service | Kafka | Transaction logging |
| Loan Service | Account Service | REST | Loan disbursement |
| Card Service | Account Service | REST | Card transactions |
| Admin Service | All services | REST | Management operations |

---

## Getting Started

### Prerequisites
- Java 17
- Maven 3.9+
- Docker and Docker Compose
- PostgreSQL 16 (or use Docker)

### Build All Services
```bash
cd backend
mvn clean package -DskipTests
```

### Run with Docker Compose
```bash
cd banking
docker-compose up -d
```

### Run Individually (Development)
1. Start Discovery Service:
```bash
cd backend/discovery-service
mvn spring-boot:run
```

2. Start Config Server:
```bash
cd backend/config-server
mvn spring-boot:run
```

3. Start API Gateway:
```bash
cd backend/api-gateway
mvn spring-boot:run
```

4. Start other services (in separate terminals):
```bash
cd backend/user-service && mvn spring-boot:run
cd backend/account-service && mvn spring-boot:run
cd backend/transaction-service && mvn spring-boot:run
```

---

## API Endpoints

### Authentication
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/auth/register | Register new user |
| POST | /api/auth/login | Login and get JWT token |

### Accounts
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/accounts | List all accounts |
| GET | /api/accounts/{id} | Get account by ID |
| GET | /api/accounts/number/{accountNumber} | Get account by number |
| GET | /api/accounts/user/{userId} | Get accounts by user |
| POST | /api/accounts | Create new account |
| PUT | /api/accounts/{id} | Update account |
| DELETE | /api/accounts/{id} | Delete account |
| POST | /api/accounts/{accountNumber}/deposit | Deposit money |
| POST | /api/accounts/{accountNumber}/withdraw | Withdraw money |

### Transactions
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | /api/transactions | List all transactions |
| GET | /api/transactions/{id} | Get transaction by ID |
| GET | /api/transactions/account/{accountNumber} | Get transactions by account |
| POST | /api/transactions | Create transaction |

---

## Security Implementation

### JWT Authentication Flow
1. User registers or logs in via `/api/auth/login`
2. Server validates credentials and returns JWT token
3. Client includes token in Authorization header: `Bearer <token>`
4. API Gateway validates token before routing requests
5. Each service validates token for protected endpoints

### Security Configuration
- Passwords encrypted with BCrypt
- JWT tokens with 24-hour expiration
- Role-based access control (RBAC)
- Protected endpoints require valid JWT

### Roles
- `CUSTOMER` - Regular bank customer
- `STAFF` - Bank staff member
- `ADMIN` - System administrator

---

## Database Configuration

### PostgreSQL Databases (per service)
Each service has its own database schema:

| Service | Database Name | Schema |
|---------|--------------|--------|
| user-service | banking_user | users |
| account-service | banking_account | accounts |
| transaction-service | banking_transaction | transactions |
| loan-service | banking_loan | loans |
| card-service | banking_card | cards |
| notification-service | banking_notification | notifications |
| account-statement-service | banking_statement | statements |
| currency-exchange-service | banking_exchange | exchange_rates |
| audit-service | banking_audit | audit_logs |
| admin-service | banking_admin | admin_data |

### Connection Properties
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/{database_name}
    username: postgres
    password: postgres
  jpa:
    hibernate:
      ddl-auto: update
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
```

---

## Development Guide

### Service Folder Structure
Each service follows a standard structure:

```
service-name/
├── pom.xml
├── Dockerfile
├── src/
│   └── main/
│       ├── java/
│       │   └── com/
│       │       └── banking/
│       │           └── service-name/
│       │               ├── ServiceNameApplication.java
│       │               ├── config/
│       │               ├── controller/
│       │               ├── service/
│       │               ├── repository/
│       │               ├── entity/
│       │               ├── dto/
│       │               └── exception/
│       └── resources/
│           └── application.yml
└── src/
    └── test/
        └── java/
```

### Coding Standards
1. **Naming Conventions**
   - Classes: PascalCase (e.g., `UserService`)
   - Methods: camelCase (e.g., `getUserById`)
   - Variables: camelCase (e.g., `userId`)
   - Constants: UPPER_SNAKE_CASE

2. **Package Structure**
   - `controller` - REST endpoints
   - `service` - Business logic
   - `repository` - Data access
   - `entity` - JPA entities
   - `dto` - Data transfer objects
   - `config` - Configuration classes
   - `exception` - Custom exceptions

3. **Best Practices**
   - Use interfaces for services
   - Implement proper logging
   - Add validation annotations
   - Use transactions appropriately
   - Handle exceptions globally

---

## Implementation Phases

### Phase 1: Infrastructure (Priority: HIGH) ✅
- [x] Discovery Service (Eureka)
- [x] API Gateway
- [x] Config Server
- [x] Docker Compose setup

### Phase 2: Core Services (Priority: HIGH) ✅
- [x] User Service (Authentication)
- [x] Account Service (CRUD + Balance)
- [x] Transaction Service
- [ ] Unit Tests

### Phase 3: Business Services (Priority: MEDIUM)
- [ ] Loan Service - Full implementation
- [ ] Card Service - Full implementation
- [ ] Notification Service - Full implementation

### Phase 4: Reporting Services (Priority: MEDIUM)
- [ ] Account Statement Service - Full implementation
- [ ] Currency Exchange Service - Full implementation
- [ ] Audit Service - Full implementation

### Phase 5: Administration (Priority: LOW)
- [ ] Admin Service - Full implementation

### Phase 6: Advanced Features (Priority: LOW)
- [ ] Circuit Breaker Configuration
- [ ] Rate Limiting Refinement
- [ ] Caching Strategy
- [ ] API Documentation (OpenAPI/Swagger)

---

## Dependencies

### Common Dependencies (All Services)
```xml
<!-- Spring Boot -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-web</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-netflix-eureka-client</artifactId>
</dependency>

<!-- Security -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
</dependency>

<!-- Database -->
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
</dependency>

<!-- Resilience -->
<dependency>
    <groupId>io.github.resilience4j</groupId>
    <artifactId>resilience4j-spring-boot3</artifactId>
</dependency>
```

---

## Configuration Properties

### Eureka Configuration
```yaml
eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka
  instance:
    prefer-ip-address: true
```

### Gateway Routes
```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: user-service
          uri: lb://user-service
          predicates:
            - Path=/api/users/**
```

### Resilience4j Circuit Breaker
```yaml
resilience4j:
  circuitbreaker:
    instances:
      accountService:
        registerHealthIndicator: true
        slidingWindowSize: 10
        failureRateThreshold: 50
        waitDurationInOpenState: 5s
```

---

## TODO Items by Service

### user-service ✅ COMPLETE
- User registration
- JWT authentication
- Profile management

### account-service ✅ COMPLETE
- Account CRUD operations
- Deposit/withdrawal
- Balance management

### transaction-service ✅ COMPLETE
- Transaction processing
- Transaction history

### loan-service 🟡 TODO
- EMI calculation
- Loan approval workflow
- Repayment scheduling

### card-service 🟡 TODO
- Card issuance
- Card activation/blocking
- Card transactions

### notification-service 🟡 TODO
- Email notifications
- SMS integration
- Push notifications

### account-statement-service 🟡 TODO
- Statement generation
- PDF export

### currency-exchange-service 🟡 TODO
- Exchange rate API
- Currency conversion

### audit-service 🟡 TODO
- Audit logging
- Compliance reports

### admin-service 🟡 TODO
- Dashboard
- User management

---

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Run tests
5. Submit a pull request

---

## License

This project is proprietary software for banking applications.

---

## Support

For issues and questions, please refer to the project documentation or contact the development team.
