# Database Provisioning System for Banking Microservices

## Overview

This database provisioning system automates the creation and configuration of PostgreSQL databases for a microservices-based banking architecture. It provides both shell script and Java-based solutions for database provisioning.

## Table of Contents

1. [Architecture Overview](#architecture-overview)
2. [Directory Structure](#directory-structure)
3. [Features](#features)
4. [Prerequisites](#prerequisites)
5. [Quick Start](#quick-start)
6. [Configuration](#configuration)
7. [Usage](#usage)
8. [Database Naming Conventions](#database-naming-conventions)
9. [Security Considerations](#security-considerations)
10. [Troubleshooting](#troubleshooting)

---

## Architecture Overview

The banking microservices architecture consists of the following services, each with its own dedicated database:

| Service | Database | Description |
|---------|----------|-------------|
| user-service | `banking_user_db` | User authentication and management |
| account-service | `banking_account_db` | Account management |
| transaction-service | `banking_transaction_db` | Transaction processing |
| card-service | `banking_card_db` | Card management |
| loan-service | `banking_loan_db` | Loan processing |
| notification-service | `banking_notification_db` | Notification delivery |
| account-statement-service | `banking_statement_db` | Account statements |
| currency-exchange-service | `banking_exchange_db` | Currency exchange |

---

## Directory Structure

```
database-provisioning/
├── config.yaml                 # Environment configuration
├── provision-databases.sh     # Main provisioning shell script
├── README.md                  # This documentation
├── src/
│   └── main/
│       └── java/
│           └── com/
│               └── banking/
│                   └── database/
│                       └── DatabaseProvisioner.java  # Java utility
├── sql/
│   └── migrations/            # SQL migration scripts
│       ├── user-service.sql
│       ├── account-service.sql
│       ├── transaction-service.sql
│       └── ...
└── output/                    # Generated output files
    └── logs/                  # Log files
```

---

## Features

### 1. Multi-Environment Support
- Development, Staging, and Production environments
- Environment-specific database naming conventions
- Secure credential management via environment variables

### 2. Automated Database Creation
- Creates databases for each microservice
- Creates dedicated service users with appropriate permissions
- Grants schema-level privileges

### 3. Migration Support
- Automatic execution of SQL migration scripts
- Service-specific migration files
- Extensible migration framework

### 4. Connection Verification
- Tests connection after database creation
- Reports connection failures with details
- Configurable retry logic

### 5. Comprehensive Logging
- Detailed logs for debugging
- Error tracking and reporting
- Summary reports generation

### 6. Dry-Run Mode
- Preview changes without making them
- Validate configuration before execution

---

## Prerequisites

### Software Requirements
- PostgreSQL 12+ installed and running
- PostgreSQL client (`psql`) installed
- Bash shell (for shell script)
- Java 11+ (for Java utility)

### PostgreSQL Setup
1. Install PostgreSQL:
   ```bash
   # Ubuntu/Debian
   sudo apt-get install postgresql postgresql-contrib

   # CentOS/RHEL
   sudo yum install postgresql-server postgresql-contrib
   ```

2. Start PostgreSQL:
   ```bash
   sudo systemctl start postgresql
   sudo systemctl enable postgresql
   ```

3. Create admin user (if not exists):
   ```sql
   CREATE USER postgres WITH PASSWORD 'postgres' SUPERUSER;
   ```

---

## Quick Start

### Option 1: Shell Script

```bash
# Navigate to provisioning directory
cd database-provisioning

# Run provisioning for development environment
./provision-databases.sh development

# Dry run to preview changes
./provision-databases.sh development --dry-run

# Skip migrations
./provision-databases.sh development --skip-migrations

# Skip connection tests
./provision-databases.sh development --skip-tests
```

### Option 2: Java Utility

```java
import com.banking.database.DatabaseProvisioner;
import com.banking.database.DatabaseProvisioner.*;

public class Main {
    public static void main(String[] args) {
        // Create provisioner for development
        DatabaseProvisioner provisioner = new DatabaseProvisioner(
            DatabaseProvisioner.Environment.DEVELOPMENT
        );
        
        // Provision all databases
        ProvisioningResult result = provisioner.provisionAll();
        
        // Check results
        System.out.println("Success: " + result.isSuccess());
        System.out.println("Created: " + result.getSuccessfulServices());
        System.out.println("Failed: " + result.getFailedServices());
        
        // Get connection details
        List<DatabaseConnectionInfo> connections = result.getConnectionInfos();
    }
}
```

---

## Configuration

### Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `DB_HOST` | PostgreSQL host | localhost |
| `DB_PORT` | PostgreSQL port | 5432 |
| `DB_USER` | Admin username | postgres |
| `DB_PASSWORD` | Admin password | postgres |
| `USER_SVC_PASSWORD` | user-service password | (from config) |
| `ACCOUNT_SVC_PASSWORD` | account-service password | (from config) |
| `TRANSACTION_SVC_PASSWORD` | transaction-service password | (from config) |
| `CARD_SVC_PASSWORD` | card-service password | (from config) |
| `LOAN_SVC_PASSWORD` | loan-service password | (from config) |
| `NOTIFICATION_SVC_PASSWORD` | notification-service password | (from config) |
| `STATEMENT_SVC_PASSWORD` | statement-service password | (from config) |
| `EXCHANGE_SVC_PASSWORD` | exchange-service password | (from config) |

### config.yaml

The configuration file supports three environments:

```yaml
environments:
  development:
    host: "localhost"
    databases:
      - service_name: "user-service"
        database_name: "banking_user_db"
  
  staging:
    host: "staging-db.banking.com"
    databases:
      - service_name: "user-service"
        database_name: "staging_user_db"
  
  production:
    host: "prod-db.banking.com"
    databases:
      - service_name: "user-service"
        database_name: "prod_user_db"
```

---

## Usage

### Shell Script Commands

```bash
# Development environment (default)
./provision-databases.sh

# Staging environment
./provision-databases.sh staging

# Production environment
./provision-databases.sh production

# Dry run
./provision-databases.sh development --dry-run

# Skip migrations
./provision-databases.sh development --skip-migrations

# Skip tests
./provision-databases.sh development --skip-tests

# Combined options
./provision-databases.sh staging --dry-run --skip-migrations

# Help
./provision-databases.sh --help
```

### Java Utility Commands

```bash
# Compile
javac -cp ".:postgresql-driver.jar" DatabaseProvisioner.java

# Run
java -cp ".:postgresql-driver.jar" DatabaseProvisioner development

# With options
java -cp ".:postgresql-driver.jar" DatabaseProvisioner production --dry-run
```

---

## Database Naming Conventions

### Environment-Specific Naming

| Environment | Prefix | Example |
|-------------|--------|---------|
| Development | `banking_` | `banking_user_db` |
| Staging | `staging_` | `staging_user_db` |
| Production | `prod_` | `prod_user_db` |

### User Naming

Each service gets a dedicated database user following the pattern:
```
{service_name}_svc
```

Examples:
- `user_svc` for user-service
- `account_svc` for account-service
- `transaction_svc` for transaction-service

---

## Security Considerations

### Password Management

1. **Never commit passwords** to version control
2. Use environment variables for production
3. Use strong, unique passwords for each service
4. Rotate passwords regularly

### Recommended Practices

```bash
# Set passwords via environment variables
export DB_PASSWORD="your-secure-password"
export USER_SVC_PASSWORD="unique-user-password"
export ACCOUNT_SVC_PASSWORD="unique-account-password"
# ... etc
```

### Permission Model

Each service user gets:
- `CONNECT` permission on their database
- `ALL PRIVILEGES` on their database
- `ALL PRIVILEGES` on schema `public`
- Ownership of their database

---

## Troubleshooting

### Common Issues

#### 1. "Cannot connect to PostgreSQL server"
```bash
# Check PostgreSQL is running
sudo systemctl status postgresql

# Check connection
psql -h localhost -U postgres -d postgres

# Verify credentials
export PGPASSWORD='your-password'
psql -h localhost -U postgres
```

#### 2. "Database already exists"
This is normal - the script will skip existing databases. To force recreate:
```sql
DROP DATABASE banking_user_db;
```

#### 3. "Permission denied"
Ensure the admin user has sufficient privileges:
```sql
GRANT ALL PRIVILEGES ON DATABASE * TO postgres WITH GRANT OPTION;
```

#### 4. "Connection test failed"
Check firewall settings:
```bash
# PostgreSQL port
sudo ufw allow 5432/tcp
```

### Debug Mode

Enable verbose logging by setting:
```bash
export PSQL_VERBOSE=1
```

### Log Files

Check logs in:
- `logs/provisioning-*.log` - Main provisioning logs
- `logs/migrations.log` - Migration execution logs

---

## Output Files

After successful provisioning, the following files are generated:

1. **Provisioning Summary**: `output/provisioning-summary-{timestamp}.txt`
2. **Connection Details**: `output/database-connection-details.txt`

### Example Connection Details Output

```
# user-service
spring.datasource.url=jdbc:postgresql://localhost:5432/banking_user_db
spring.datasource.username=user_svc
spring.datasource.password=user_svc_dev

# account-service
spring.datasource.url=jdbc:postgresql://localhost:5432/banking_account_db
spring.datasource.username=account_svc
spring.datasource.password=account_svc_dev
```

---

## Spring Boot Integration

Add the connection details to each service's `application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/banking_user_db
    username: user_svc
    password: user_svc_dev
    driver-class-name: org.postgresql.Driver
  jpa:
    hibernate:
      ddl-auto: update
    show-sql: false
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
```

---

## License

This project is part of the Banking Microservices Platform.

---

## Support

For issues and questions:
- Check the troubleshooting section
- Review log files in `logs/`
- Verify PostgreSQL is running correctly
