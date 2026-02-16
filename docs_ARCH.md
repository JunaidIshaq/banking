# Banking Project Architecture

## Components

- Angular frontend (`frontend/angular-banking`) running on `4200`
- Eureka discovery service (`backend/discovery-service`) on `8761`
- API Gateway (`backend/api-gateway`) on `8080`
- Account service (`backend/account-service`) on `8081`
- Transaction service (`backend/transaction-service`) on `8082`

## Request Flow

1. Browser calls Angular frontend.
2. Angular frontend calls API Gateway:
   - `/api/accounts`
   - `/api/transactions`
3. API Gateway routes requests to service instances via Eureka:
   - `account-service`
   - `transaction-service`

## Service Contracts

- `GET /api/accounts` → list of `AccountDto`
- `GET /api/transactions` → list of `TransactionDto`

## Next Steps for Production

- add persistence (PostgreSQL per service)
- add identity and access management (OAuth2/OIDC)
- add distributed tracing and centralized logging
- add CI pipeline for lint/build/test/container image
