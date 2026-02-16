# Banking Microservices + Angular Frontend

This repository contains a starter full-stack banking platform with:

- **Frontend:** Angular standalone app (`frontend/angular-banking`)
- **Backend:** Spring Boot microservices (`backend/*`)
- **Architecture:** Discovery + API Gateway + domain services

## Backend services

1. **discovery-service** (Eureka server) — `:8761`
2. **api-gateway** (Spring Cloud Gateway) — `:8080`
3. **account-service** — `:8081`
4. **transaction-service** — `:8082`
5. **common** shared DTO module

## Frontend

Angular app fetches data from the gateway endpoints:

- `GET /api/accounts`
- `GET /api/transactions`

Gateway forwards requests to services discovered in Eureka.

## Run locally

### Backend

```bash
cd backend
mvn clean package
```

Then start services (in separate terminals):

```bash
cd backend/discovery-service && mvn spring-boot:run
cd backend/api-gateway && mvn spring-boot:run
cd backend/account-service && mvn spring-boot:run
cd backend/transaction-service && mvn spring-boot:run
```

### Frontend

```bash
cd frontend/angular-banking
npm install
npm start
```

Open `http://localhost:4200`.


## Branch and PR visibility

All generated code is currently committed on the active working branch (not directly on `main`).
To land it in `main`, open/merge a PR from this branch into `main` in your Git hosting UI.

## Notes

- This is a starter template to accelerate implementation.
- Replace in-memory sample data with databases and messaging for production-grade workflows.

## Additional documentation

- Detailed architecture notes: `docs_ARCH.md`
