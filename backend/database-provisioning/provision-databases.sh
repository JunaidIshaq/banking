#!/bin/bash

################################################################################
# Database Provisioning Script for Banking Microservices Architecture
# ============================================================================
# This script creates PostgreSQL databases for each microservice with proper
# user permissions, executes migration scripts, and performs connection tests.
#
# Usage: ./provision-databases.sh [environment] [options]
#   environment: development | staging | production (default: development)
#   options:
#     --skip-migrations    Skip SQL migration execution
#     --skip-tests         Skip connection verification tests
#     --dry-run            Show what would be created without making changes
#     --help               Show this help message
#
# Requirements:
#   - PostgreSQL client (psql) installed
#   - PostgreSQL server running
#   - Valid credentials (default: postgres/postgres)
#
# Author: Banking Platform Team
# Version: 1.0.0
################################################################################

set -o pipefail

# Color codes for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color
BOLD='\033[1m'

# Script configuration
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
CONFIG_FILE="${SCRIPT_DIR}/config.yaml"
LOG_DIR="${SCRIPT_DIR}/logs"
OUTPUT_DIR="${SCRIPT_DIR}/output"
MIGRATIONS_DIR="${SCRIPT_DIR}/sql/migrations"

# Default values
ENVIRONMENT="development"
SKIP_MIGRATIONS=false
SKIP_TESTS=false
DRY_RUN=false

# Database configuration (will be loaded from config.yaml or environment)
DB_HOST="${DB_HOST:-localhost}"
DB_PORT="${DB_PORT:-5432}"
DB_USER="${DB_USER:-postgres}"
DB_PASSWORD="${DB_PASSWORD:-postgres}"

# Service configurations
declare -A SERVICE_DATABASES
declare -A SERVICE_USERS
declare -A SERVICE_PASSWORDS

################################################################################
# Function: display_help
################################################################################
display_help() {
    echo -e "${BOLD}Database Provisioning Script for Banking Microservices${NC}"
    echo ""
    echo -e "${BOLD}Usage:${NC}"
    echo "  $0 [environment] [options]"
    echo ""
    echo -e "${BOLD}Environment:${NC}"
    echo "  development    Development environment (default)"
    echo "  staging        Staging environment"
    echo "  production     Production environment"
    echo ""
    echo -e "${BOLD}Options:${NC}"
    echo "  --skip-migrations    Skip SQL migration execution"
    echo "  --skip-tests         Skip connection verification tests"
    echo "  --dry-run            Show what would be created without making changes"
    echo "  --help               Show this help message"
    echo ""
    echo -e "${BOLD}Environment Variables:${NC}"
    echo "  DB_HOST              PostgreSQL host (default: localhost)"
    echo "  DB_PORT              PostgreSQL port (default: 5432)"
    echo "  DB_USER              PostgreSQL admin user (default: postgres)"
    echo "  DB_PASSWORD          PostgreSQL admin password (default: postgres)"
    echo ""
    echo -e "${BOLD}Examples:${NC}"
    echo "  $0                    # Run with defaults (development)"
    echo "  $0 staging            # Provision staging databases"
    echo "  $0 production --dry-run  # Preview production provisioning"
    echo ""
}

################################################################################
# Function: log_message
# Arguments: level, message
################################################################################
log_message() {
    local level="$1"
    local message="$2"
    local timestamp=$(date '+%Y-%m-%d %H:%M:%S')
    local log_file="${LOG_DIR}/provisioning-$(date '+%Y%m%d-%H%M%S').log"
    
    # Ensure log directory exists
    mkdir -p "${LOG_DIR}"
    
    # Format message based on level
    case "$level" in
        "INFO")
            echo -e "${BLUE}[INFO]${NC} $message"
            ;;
        "SUCCESS")
            echo -e "${GREEN}[SUCCESS]${NC} $message"
            ;;
        "WARNING")
            echo -e "${YELLOW}[WARNING]${NC} $message"
            ;;
        "ERROR")
            echo -e "${RED}[ERROR]${NC} $message"
            ;;
        *)
            echo "[$level] $message"
            ;;
    esac
    
    # Write to log file
    echo "[$timestamp] [$level] $message" >> "$log_file"
}

################################################################################
# Function: log_error
# Arguments: message
################################################################################
log_error() {
    log_message "ERROR" "$1"
}

################################################################################
# Function: check_dependencies
################################################################################
check_dependencies() {
    log_message "INFO" "Checking dependencies..."
    
    # Check for psql
    if ! command -v psql &> /dev/null; then
        log_error "PostgreSQL client (psql) is not installed. Please install it first."
        exit 1
    fi
    
    # Check for PostgreSQL server
    if ! PGPASSWORD="$DB_PASSWORD" psql -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -d postgres -c "SELECT 1" &> /dev/null; then
        log_error "Cannot connect to PostgreSQL server at ${DB_HOST}:${DB_PORT}"
        log_error "Please ensure PostgreSQL is running and credentials are correct."
        exit 1
    fi
    
    log_message "SUCCESS" "All dependencies satisfied"
}

################################################################################
# Function: parse_config
################################################################################
parse_config() {
    log_message "INFO" "Parsing configuration for environment: $ENVIRONMENT"
    
    # Parse YAML config file using grep and awk (simple parser)
    # For more complex YAML, consider using yq or python
    
    # Set service databases based on environment
    case "$ENVIRONMENT" in
        development)
            SERVICE_DATABASES=(
                ["user-service"]="banking_user_db"
                ["account-service"]="banking_account_db"
                ["transaction-service"]="banking_transaction_db"
                ["card-service"]="banking_card_db"
                ["loan-service"]="banking_loan_db"
                ["notification-service"]="banking_notification_db"
                ["account-statement-service"]="banking_statement_db"
                ["currency-exchange-service"]="banking_exchange_db"
                ["discovery-service"]="banking_discovery_db"
                ["config-server"]="banking_config_db"
            )
            ;;
        staging)
            SERVICE_DATABASES=(
                ["user-service"]="staging_user_db"
                ["account-service"]="staging_account_db"
                ["transaction-service"]="staging_transaction_db"
                ["card-service"]="staging_card_db"
                ["loan-service"]="staging_loan_db"
                ["notification-service"]="staging_notification_db"
                ["account-statement-service"]="staging_statement_db"
                ["currency-exchange-service"]="staging_exchange_db"
            )
            ;;
        production)
            SERVICE_DATABASES=(
                ["user-service"]="prod_user_db"
                ["account-service"]="prod_account_db"
                ["transaction-service"]="prod_transaction_db"
                ["card-service"]="prod_card_db"
                ["loan-service"]="prod_loan_db"
                ["notification-service"]="prod_notification_db"
                ["account-statement-service"]="prod_statement_db"
                ["currency-exchange-service"]="prod_exchange_db"
            )
            ;;
    esac
    
    # Set service users
    SERVICE_USERS=(
        ["user-service"]="user_svc"
        ["account-service"]="account_svc"
        ["transaction-service"]="transaction_svc"
        ["card-service"]="card_svc"
        ["loan-service"]="loan_svc"
        ["notification-service"]="notification_svc"
        ["account-statement-service"]="statement_svc"
        ["currency-exchange-service"]="exchange_svc"
        ["discovery-service"]="discovery_svc"
        ["config-server"]="config_svc"
    )
    
    # Set service passwords (from environment variables or defaults for dev)
    if [ "$ENVIRONMENT" == "development" ]; then
        SERVICE_PASSWORDS=(
            ["user-service"]="user_svc_dev"
            ["account-service"]="account_svc_dev"
            ["transaction-service"]="transaction_svc_dev"
            ["card-service"]="card_svc_dev"
            ["loan-service"]="loan_svc_dev"
            ["notification-service"]="notification_svc_dev"
            ["account-statement-service"]="statement_svc_dev"
            ["currency-exchange-service"]="exchange_svc_dev"
            ["discovery-service"]="discovery_svc_dev"
            ["config-server"]="config_svc_dev"
        )
    else
        # Use environment variables for staging/production
        SERVICE_PASSWORDS=(
            ["user-service"]="${USER_SVC_PASSWORD:-}"
            ["account-service"]="${ACCOUNT_SVC_PASSWORD:-}"
            ["transaction-service"]="${TRANSACTION_SVC_PASSWORD:-}"
            ["card-service"]="${CARD_SVC_PASSWORD:-}"
            ["loan-service"]="${LOAN_SVC_PASSWORD:-}"
            ["notification-service"]="${NOTIFICATION_SVC_PASSWORD:-}"
            ["account-statement-service"]="${STATEMENT_SVC_PASSWORD:-}"
            ["currency-exchange-service"]="${EXCHANGE_SVC_PASSWORD:-}"
        )
    fi
    
    log_message "SUCCESS" "Configuration parsed successfully"
}

################################################################################
# Function: execute_sql
# Arguments: sql_command, database_name (optional)
################################################################################
execute_sql() {
    local sql="$1"
    local database="${2:-postgres}"
    
    PGPASSWORD="$DB_PASSWORD" psql -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -d "$database" -c "$sql" 2>&1
}

################################################################################
# Function: database_exists
# Arguments: database_name
################################################################################
database_exists() {
    local db_name="$1"
    
    local result=$(execute_sql "SELECT 1 FROM pg_database WHERE datname = '$db_name'" | grep -c "1 row" || echo "0")
    [ "$result" -gt 0 ]
}

################################################################################
# Function: user_exists
# Arguments: username
################################################################################
user_exists() {
    local username="$1"
    
    local result=$(execute_sql "SELECT 1 FROM pg_roles WHERE rolname = '$username'" | grep -c "1 row" || echo "0")
    [ "$result" -gt 0 ]
}

################################################################################
# Function: create_database
# Arguments: database_name, description
################################################################################
create_database() {
    local db_name="$1"
    local description="$2"
    
    if [ "$DRY_RUN" == "true" ]; then
        log_message "INFO" "[DRY-RUN] Would create database: $db_name"
        return 0
    fi
    
    if database_exists "$db_name"; then
        log_message "WARNING" "Database '$db_name' already exists, skipping creation"
        return 0
    fi
    
    log_message "INFO" "Creating database: $db_name"
    
    if execute_sql "CREATE DATABASE $db_name"; then
        log_message "SUCCESS" "Database '$db_name' created successfully"
        return 0
    else
        log_error "Failed to create database: $db_name"
        return 1
    fi
}

################################################################################
# Function: create_service_user
# Arguments: username, password
################################################################################
create_service_user() {
    local username="$1"
    local password="$2"
    
    if [ "$DRY_RUN" == "true" ]; then
        log_message "INFO" "[DRY-RUN] Would create user: $username"
        return 0
    fi
    
    if [ -z "$password" ]; then
        log_error "Password not provided for user: $username"
        return 1
    fi
    
    if user_exists "$username"; then
        log_message "WARNING" "User '$username' already exists, updating password"
        execute_sql "ALTER USER $username WITH PASSWORD '$password'"
        return $?
    fi
    
    log_message "INFO" "Creating user: $username"
    
    if execute_sql "CREATE USER $username WITH PASSWORD '$password'"; then
        log_message "SUCCESS" "User '$username' created successfully"
        return 0
    else
        log_error "Failed to create user: $username"
        return 1
    fi
}

################################################################################
# Function: grant_database_permissions
# Arguments: database_name, username
################################################################################
grant_database_permissions() {
    local db_name="$1"
    local username="$2"
    
    if [ "$DRY_RUN" == "true" ]; then
        log_message "INFO" "[DRY-RUN] Would grant permissions on $db_name to $username"
        return 0
    fi
    
    log_message "INFO" "Granting permissions on '$db_name' to '$username'"
    
    # Grant connect permission
    execute_sql "GRANT CONNECT ON DATABASE $db_name TO $username" || log_error "Failed to grant CONNECT"
    
    # Grant schema permissions
    execute_sql "GRANT ALL PRIVILEGES ON DATABASE $db_name TO $username" || log_error "Failed to grant privileges"
    
    # Grant schema-specific permissions
    execute_sql "GRANT ALL ON SCHEMA public TO $username" "$db_name" || log_error "Failed to grant schema privileges"
    execute_sql "GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO $username" "$db_name" || log_error "Failed to grant table privileges"
    execute_sql "GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO $username" "$db_name" || log_error "Failed to grant sequence privileges"
    
    # Make the user the owner of the database
    execute_sql "ALTER DATABASE $db_name OWNER TO $username" || log_error "Failed to set owner"
    
    log_message "SUCCESS" "Permissions granted on '$db_name' to '$username'"
    return 0
}

################################################################################
# Function: test_connection
# Arguments: database_name, username, password
################################################################################
test_connection() {
    local db_name="$1"
    local username="$2"
    local password="$3"
    
    if [ "$SKIP_TESTS" == "true" ]; then
        log_message "INFO" "Skipping connection test for $db_name"
        return 0
    fi
    
    if [ "$DRY_RUN" == "true" ]; then
        log_message "INFO" "[DRY-RUN] Would test connection to: $db_name"
        return 0
    fi
    
    log_message "INFO" "Testing connection to database: $db_name"
    
    # Try to connect to the database
    if PGPASSWORD="$password" psql -h "$DB_HOST" -p "$DB_PORT" -U "$username" -d "$db_name" -c "SELECT 1" &> /dev/null; then
        log_message "SUCCESS" "Connection test passed for '$db_name'"
        return 0
    else
        log_error "Connection test failed for '$db_name'"
        return 1
    fi
}

################################################################################
# Function: execute_migrations
# Arguments: database_name, service_name
################################################################################
execute_migrations() {
    local db_name="$1"
    local service_name="$2"
    
    if [ "$SKIP_MIGRATIONS" == "true" ]; then
        log_message "INFO" "Skipping migrations for $db_name"
        return 0
    fi
    
    if [ "$DRY_RUN" == "true" ]; then
        log_message "INFO" "[DRY-RUN] Would execute migrations for $db_name"
        return 0
    fi
    
    # Check if migrations directory exists for the service
    local migration_file="${MIGRATIONS_DIR}/${service_name}.sql"
    
    if [ ! -f "$migration_file" ]; then
        log_message "INFO" "No migration file found for $service_name at $migration_file"
        return 0
    fi
    
    log_message "INFO" "Executing migrations for $service_name from $migration_file"
    
    # Execute the migration file
    if PGPASSWORD="$DB_PASSWORD" psql -h "$DB_HOST" -p "$DB_PORT" -U "$DB_USER" -d "$db_name" -f "$migration_file" >> "${LOG_DIR}/migrations.log" 2>&1; then
        log_message "SUCCESS" "Migrations executed successfully for $service_name"
        return 0
    else
        log_error "Failed to execute migrations for $service_name"
        return 1
    fi
}

################################################################################
# Function: generate_service_config
# Arguments: service_name, database_name, username, password
################################################################################
generate_service_config() {
    local service_name="$1"
    local db_name="$2"
    local username="$3"
    local password="$4"
    
    local config_entry="------------------------------------------------------------------------
Service: $service_name
Database: $db_name
Host: $DB_HOST
Port: $DB_PORT
Username: $username
Password: $password
Connection URL: jdbc:postgresql://${DB_HOST}:${DB_PORT}/${db_name}

Spring Datasource Config:
  spring.datasource.url=jdbc:postgresql://${DB_HOST}:${DB_PORT}/${db_name}
  spring.datasource.username=${username}
  spring.datasource.password=${password}
------------------------------------------------------------------------"
    
    echo "$config_entry"
}

################################################################################
# Function: provision_service_database
# Arguments: service_name
################################################################################
provision_service_database() {
    local service_name="$1"
    local db_name="${SERVICE_DATABASES[$service_name]}"
    local username="${SERVICE_USERS[$service_name]}"
    local password="${SERVICE_PASSWORDS[$service_name]}"
    
    echo ""
    echo -e "${BOLD}================================================================${NC}"
    echo -e "${BOLD}Provisioning database for: $service_name${NC}"
    echo -e "${BOLD}================================================================${NC}"
    
    local error_count=0
    
    # Step 1: Create the database
    if ! create_database "$db_name" "$service_name database"; then
        ((error_count++))
    fi
    
    # Step 2: Create the service user
    if ! create_service_user "$username" "$password"; then
        ((error_count++))
    fi
    
    # Step 3: Grant permissions
    if ! grant_database_permissions "$db_name" "$username"; then
        ((error_count++))
    fi
    
    # Step 4: Execute migrations
    if ! execute_migrations "$db_name" "$service_name"; then
        ((error_count++))
    fi
    
    # Step 5: Test connection
    if ! test_connection "$db_name" "$username" "$password"; then
        ((error_count++))
    fi
    
    # Generate configuration output
    if [ "$DRY_RUN" != "true" ]; then
        local config=$(generate_service_config "$service_name" "$db_name" "$username" "$password")
        echo "$config" >> "${OUTPUT_DIR}/database-connection-details.txt"
    fi
    
    if [ $error_count -eq 0 ]; then
        log_message "SUCCESS" "Database provisioning completed for $service_name"
        return 0
    else
        log_error "Database provisioning completed with $error_count error(s) for $service_name"
        return 1
    fi
}

################################################################################
# Function: generate_summary_report
################################################################################
generate_summary_report() {
    local output_file="${OUTPUT_DIR}/provisioning-summary-$(date '+%Y%m%d-%H%M%S').txt"
    
    mkdir -p "${OUTPUT_DIR}"
    
    {
        echo "========================================"
        echo "DATABASE PROVISIONING SUMMARY REPORT"
        echo "========================================"
        echo ""
        echo "Environment: $ENVIRONMENT"
        echo "Date: $(date '+%Y-%m-%d %H:%M:%S')"
        echo "PostgreSQL Host: $DB_HOST:$DB_PORT"
        echo "Admin User: $DB_USER"
        echo ""
        echo "========================================"
        echo "DATABASES CREATED"
        echo "========================================"
        
        for service_name in "${!SERVICE_DATABASES[@]}"; do
            local db_name="${SERVICE_DATABASES[$service_name]}"
            local username="${SERVICE_USERS[$service_name]}"
            echo "- $service_name -> $db_name (user: $username)"
        done
        
        echo ""
        echo "========================================"
        echo "CONNECTION DETAILS"
        echo "========================================"
        echo "See: database-connection-details.txt"
        
        if [ -f "${OUTPUT_DIR}/database-connection-details.txt" ]; then
            echo ""
            cat "${OUTPUT_DIR}/database-connection-details.txt"
        fi
        
        echo ""
        echo "========================================"
        echo "CONFIGURATION FILES GENERATED"
        echo "========================================"
        echo "- Provisioning summary: $output_file"
        echo "- Connection details: ${OUTPUT_DIR}/database-connection-details.txt"
        echo "- Logs: ${LOG_DIR}/provisioning-*.log"
        
    } > "$output_file"
    
    echo -e "${GREEN}Summary report generated: $output_file${NC}"
    cat "$output_file"
}

################################################################################
# Function: main
################################################################################
main() {
    # Parse command line arguments
    while [[ $# -gt 0 ]]; do
        case $1 in
            development|staging|production)
                ENVIRONMENT="$1"
                shift
                ;;
            --skip-migrations)
                SKIP_MIGRATIONS=true
                shift
                ;;
            --skip-tests)
                SKIP_TESTS=true
                shift
                ;;
            --dry-run)
                DRY_RUN=true
                shift
                ;;
            --help|-h)
                display_help
                exit 0
                ;;
            *)
                log_error "Unknown option: $1"
                display_help
                exit 1
                ;;
        esac
    done
    
    echo -e "${BOLD}========================================${NC}"
    echo -e "${BOLD}Database Provisioning Script${NC}"
    echo -e "${BOLD}========================================${NC}"
    echo ""
    log_message "INFO" "Starting database provisioning for environment: $ENVIRONMENT"
    log_message "INFO" "PostgreSQL Server: $DB_HOST:$DB_PORT"
    log_message "INFO" "Admin User: $DB_USER"
    
    if [ "$DRY_RUN" == "true" ]; then
        log_message "WARNING" "DRY RUN MODE - No changes will be made"
    fi
    
    # Create required directories
    mkdir -p "${LOG_DIR}"
    mkdir -p "${OUTPUT_DIR}"
    mkdir -p "${MIGRATIONS_DIR}"
    
    # Check dependencies
    check_dependencies
    
    # Parse configuration
    parse_config
    
    # Track overall success
    local total_services=0
    local successful_services=0
    local failed_services=0
    
    # Provision databases for each service
    for service_name in "${!SERVICE_DATABASES[@]}"; do
        ((total_services++))
        if provision_service_database "$service_name"; then
            ((successful_services++))
        else
            ((failed_services++))
        fi
    done
    
    # Generate summary report
    generate_summary_report
    
    # Print final summary
    echo ""
    echo -e "${BOLD}========================================${NC}"
    echo -e "${BOLD}PROVISIONING COMPLETE${NC}"
    echo -e "${BOLD}========================================${NC}"
    echo ""
    echo "Total services: $total_services"
    echo -e "Successful: ${GREEN}$successful_services${NC}"
    echo -e "Failed: ${RED}$failed_services${NC}"
    echo ""
    
    if [ $failed_services -gt 0 ]; then
        log_error "Some databases failed to provision. Check logs for details."
        exit 1
    else
        log_message "SUCCESS" "All databases provisioned successfully!"
        exit 0
    fi
}

# Run main function
main "$@"
