package com.banking.database;

import java.io.*;
import java.nio.file.*;
import java.sql.*;
import java.util.*;
import java.util.regex.*;

/**
 * Database Provisioner Utility for Banking Microservices
 * =========================================================
 * This class provides programmatic database provisioning capabilities
 * for the banking microservices architecture.
 *
 * Features:
 * - Create databases for each microservice
 * - Create service-specific users with appropriate permissions
 * - Execute SQL migration scripts
 * - Verify connections after creation
 * - Environment-based configuration (dev, staging, production)
 * - Comprehensive logging and error handling
 *
 * Usage:
 *   DatabaseProvisioner provisioner = new DatabaseProvisioner(Environment.DEVELOPMENT);
 *   provisioner.provisionAll();
 *   List<DatabaseConnectionInfo> connections = provisioner.getConnectionDetails();
 *
 * @author Banking Platform Team
 * @version 1.0.0
 */
public class DatabaseProvisioner {

    /**
     * Environment enumeration for different deployment environments
     */
    public enum Environment {
        DEVELOPMENT("development", "localhost", 5432),
        STAGING("staging", "staging-db.banking.com", 5432),
        PRODUCTION("production", "prod-db.banking.com", 5432);

        private final String name;
        private final String defaultHost;
        private final int defaultPort;

        Environment(String name, String defaultHost, int defaultPort) {
            this.name = name;
            this.defaultHost = defaultHost;
            this.defaultPort = defaultPort;
        }

        public String getName() { return name; }
        public String getDefaultHost() { return defaultHost; }
        public int getDefaultPort() { return defaultPort; }
    }

    /**
     * Database configuration holder
     */
    public static class DatabaseConfig {
        private String host;
        private int port;
        private String adminUser;
        private String adminPassword;
        private Environment environment;

        public DatabaseConfig(Environment environment) {
            this.environment = environment;
            this.host = System.getenv().getOrDefault("DB_HOST", environment.getDefaultHost());
            this.port = Integer.parseInt(System.getenv().getOrDefault("DB_PORT", String.valueOf(environment.getDefaultPort())));
            this.adminUser = System.getenv().getOrDefault("DB_USER", "postgres");
            this.adminPassword = System.getenv().getOrDefault("DB_PASSWORD", "postgres");
        }

        // Getters and setters
        public String getHost() { return host; }
        public void setHost(String host) { this.host = host; }
        public int getPort() { return port; }
        public void setPort(int port) { this.port = port; }
        public String getAdminUser() { return adminUser; }
        public void setAdminUser(String adminUser) { this.adminUser = adminUser; }
        public String getAdminPassword() { return adminPassword; }
        public void setAdminPassword(String adminPassword) { this.adminPassword = adminPassword; }
        public Environment getEnvironment() { return environment; }

        public String getJdbcUrl() {
            return String.format("jdbc:postgresql://%s:%d/postgres", host, port);
        }

        public String getJdbcUrl(String database) {
            return String.format("jdbc:postgresql://%s:%d/%s", host, port, database);
        }
    }

    /**
     * Service database configuration
     */
    public static class ServiceDatabaseConfig {
        private final String serviceName;
        private final String databaseName;
        private final String username;
        private final String password;
        private final String description;

        public ServiceDatabaseConfig(String serviceName, String databaseName, 
                                     String username, String password, String description) {
            this.serviceName = serviceName;
            this.databaseName = databaseName;
            this.username = username;
            this.password = password;
            this.description = description;
        }

        public String getServiceName() { return serviceName; }
        public String getDatabaseName() { return databaseName; }
        public String getUsername() { return username; }
        public String getPassword() { return password; }
        public String getDescription() { return description; }

        public String getJdbcUrl(String host, int port) {
            return String.format("jdbc:postgresql://%s:%d/%s", host, port, databaseName);
        }
    }

    /**
     * Connection information for a provisioned database
     */
    public static class DatabaseConnectionInfo {
        private final String serviceName;
        private final String databaseName;
        private final String host;
        private final int port;
        private final String username;
        private final String password;
        private final String jdbcUrl;
        private boolean connected;
        private String errorMessage;

        public DatabaseConnectionInfo(ServiceDatabaseConfig config, String host, int port) {
            this.serviceName = config.getServiceName();
            this.databaseName = config.getDatabaseName();
            this.host = host;
            this.port = port;
            this.username = config.getUsername();
            this.password = config.getPassword();
            this.jdbcUrl = config.getJdbcUrl(host, port);
            this.connected = false;
        }

        // Getters
        public String getServiceName() { return serviceName; }
        public String getDatabaseName() { return databaseName; }
        public String getHost() { return host; }
        public int getPort() { return port; }
        public String getUsername() { return username; }
        public String getPassword() { return password; }
        public String getJdbcUrl() { return jdbcUrl; }
        public boolean isConnected() { return connected; }
        public String getErrorMessage() { return errorMessage; }

        public void setConnected(boolean connected) { this.connected = connected; }
        public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

        @Override
        public String toString() {
            return String.format(
                "DatabaseConnectionInfo{\n" +
                "  serviceName: %s,\n" +
                "  databaseName: %s,\n" +
                "  host: %s,\n" +
                "  port: %d,\n" +
                "  username: %s,\n" +
                "  password: [HIDDEN],\n" +
                "  jdbcUrl: %s,\n" +
                "  connected: %s\n" +
                "}",
                serviceName, databaseName, host, port, username, jdbcUrl, connected
            );
        }

        public String toConfigFormat() {
            return String.format(
                "# %s\n" +
                "spring.datasource.url=%s\n" +
                "spring.datasource.username=%s\n" +
                "spring.datasource.password=%s\n",
                serviceName, jdbcUrl, username, password
            );
        }
    }

    /**
     * Provisioning result
     */
    public static class ProvisioningResult {
        private final boolean success;
        private final int totalServices;
        private final int successfulServices;
        private final int failedServices;
        private final List<DatabaseConnectionInfo> connectionInfos;
        private final List<String> errors;

        public ProvisioningResult(int totalServices, int successfulServices, 
                                  int failedServices, List<DatabaseConnectionInfo> connectionInfos,
                                  List<String> errors) {
            this.success = failedServices == 0;
            this.totalServices = totalServices;
            this.successfulServices = successfulServices;
            this.failedServices = failedServices;
            this.connectionInfos = connectionInfos;
            this.errors = errors;
        }

        public boolean isSuccess() { return success; }
        public int getTotalServices() { return totalServices; }
        public int getSuccessfulServices() { return successfulServices; }
        public int getFailedServices() { return failedServices; }
        public List<DatabaseConnectionInfo> getConnectionInfos() { return connectionInfos; }
        public List<String> getErrors() { return errors; }
    }

    // Configuration
    private final DatabaseConfig config;
    private final List<ServiceDatabaseConfig> serviceConfigs;
    private final List<DatabaseConnectionInfo> connectionInfos;
    private final List<String> errors;
    private final Logger logger;
    private boolean skipMigrations = false;
    private boolean skipTests = false;
    private boolean dryRun = false;
    private String migrationsDirectory = "sql/migrations";

    /**
     * Constructor with environment
     */
    public DatabaseProvisioner(Environment environment) {
        this.config = new DatabaseConfig(environment);
        this.serviceConfigs = new ArrayList<>();
        this.connectionInfos = new ArrayList<>();
        this.errors = new ArrayList<>();
        this.logger = new Logger();
        
        initializeServiceConfigs(environment);
    }

    /**
     * Initialize service configurations based on environment
     */
    private void initializeServiceConfigs(Environment environment) {
        String dbPrefix = environment == Environment.DEVELOPMENT ? "banking_" :
                          environment == Environment.STAGING ? "staging_" : "prod_";

        // Add all microservices
        serviceConfigs.add(new ServiceDatabaseConfig(
            "user-service", dbPrefix + "user_db",
            "user_svc", getPassword("USER_SVC_PASSWORD", "user_svc_dev"),
            "User management and authentication"
        ));
        
        serviceConfigs.add(new ServiceDatabaseConfig(
            "account-service", dbPrefix + "account_db",
            "account_svc", getPassword("ACCOUNT_SVC_PASSWORD", "account_svc_dev"),
            "Account management"
        ));
        
        serviceConfigs.add(new ServiceDatabaseConfig(
            "transaction-service", dbPrefix + "transaction_db",
            "transaction_svc", getPassword("TRANSACTION_SVC_PASSWORD", "transaction_svc_dev"),
            "Transaction processing"
        ));
        
        serviceConfigs.add(new ServiceDatabaseConfig(
            "card-service", dbPrefix + "card_db",
            "card_svc", getPassword("CARD_SVC_PASSWORD", "card_svc_dev"),
            "Card management"
        ));
        
        serviceConfigs.add(new ServiceDatabaseConfig(
            "loan-service", dbPrefix + "loan_db",
            "loan_svc", getPassword("LOAN_SVC_PASSWORD", "loan_svc_dev"),
            "Loan processing"
        ));
        
        serviceConfigs.add(new ServiceDatabaseConfig(
            "notification-service", dbPrefix + "notification_db",
            "notification_svc", getPassword("NOTIFICATION_SVC_PASSWORD", "notification_svc_dev"),
            "Notification delivery"
        ));
        
        serviceConfigs.add(new ServiceDatabaseConfig(
            "account-statement-service", dbPrefix + "statement_db",
            "statement_svc", getPassword("STATEMENT_SVC_PASSWORD", "statement_svc_dev"),
            "Account statements"
        ));
        
        serviceConfigs.add(new ServiceDatabaseConfig(
            "currency-exchange-service", dbPrefix + "exchange_db",
            "exchange_svc", getPassword("EXCHANGE_SVC_PASSWORD", "exchange_svc_dev"),
            "Currency exchange"
        ));

        // Only add discovery and config-server for development
        if (environment == Environment.DEVELOPMENT) {
            serviceConfigs.add(new ServiceDatabaseConfig(
                "discovery-service", dbPrefix + "discovery_db",
                "discovery_svc", getPassword("DISCOVERY_SVC_PASSWORD", "discovery_svc_dev"),
                "Service discovery"
            ));
            
            serviceConfigs.add(new ServiceDatabaseConfig(
                "config-server", dbPrefix + "config_db",
                "config_svc", getPassword("CONFIG_SVC_PASSWORD", "config_svc_dev"),
                "Configuration server"
            ));
        }
    }

    /**
     * Get password from environment or use default
     */
    private String getPassword(String envVar, String defaultPassword) {
        String envPassword = System.getenv(envVar);
        return envPassword != null && !envPassword.isEmpty() ? envPassword : defaultPassword;
    }

    // Setters for options
    public void setSkipMigrations(boolean skipMigrations) { this.skipMigrations = skipMigrations; }
    public void setSkipTests(boolean skipTests) { this.skipTests = skipTests; }
    public void setDryRun(boolean dryRun) { this.dryRun = dryRun; }
    public void setMigrationsDirectory(String migrationsDirectory) { this.migrationsDirectory = migrationsDirectory; }

    /**
     * Get all connection details
     */
    public List<DatabaseConnectionInfo> getConnectionDetails() {
        return new ArrayList<>(connectionInfos);
    }

    /**
     * Get connection details for a specific service
     */
    public DatabaseConnectionInfo getConnectionDetails(String serviceName) {
        return connectionInfos.stream()
            .filter(info -> info.getServiceName().equals(serviceName))
            .findFirst()
            .orElse(null);
    }

    /**
     * Main provisioning method
     */
    public ProvisioningResult provisionAll() {
        logger.info("Starting database provisioning for environment: " + config.getEnvironment().getName());
        logger.info("PostgreSQL Server: " + config.getHost() + ":" + config.getPort());
        
        if (dryRun) {
            logger.warning("DRY RUN MODE - No changes will be made");
        }

        int successfulCount = 0;
        int failedCount = 0;

        try {
            // Test admin connection first
            if (!testAdminConnection()) {
                errors.add("Cannot connect to PostgreSQL server with admin credentials");
                return new ProvisioningResult(0, 0, 0, connectionInfos, errors);
            }

            // Provision each service database
            for (ServiceDatabaseConfig serviceConfig : serviceConfigs) {
                logger.info("Provisioning database for: " + serviceConfig.getServiceName());
                
                try {
                    if (provisionServiceDatabase(serviceConfig)) {
                        successfulCount++;
                    } else {
                        failedCount++;
                    }
                } catch (Exception e) {
                    logger.error("Error provisioning " + serviceConfig.getServiceName() + ": " + e.getMessage());
                    errors.add(serviceConfig.getServiceName() + ": " + e.getMessage());
                    failedCount++;
                }
            }

        } catch (Exception e) {
            logger.error("Fatal error during provisioning: " + e.getMessage());
            errors.add("Fatal error: " + e.getMessage());
        }

        logger.info("Provisioning complete. Success: " + successfulCount + ", Failed: " + failedCount);
        
        return new ProvisioningResult(
            serviceConfigs.size(), 
            successfulCount, 
            failedCount, 
            connectionInfos, 
            errors
        );
    }

    /**
     * Provision database for a single service
     */
    private boolean provisionServiceDatabase(ServiceDatabaseConfig serviceConfig) {
        boolean success = true;

        // Step 1: Create database
        if (!createDatabase(serviceConfig)) {
            success = false;
        }

        // Step 2: Create user
        if (!createUser(serviceConfig)) {
            success = false;
        }

        // Step 3: Grant permissions
        if (!grantPermissions(serviceConfig)) {
            success = false;
        }

        // Step 4: Execute migrations
        if (!skipMigrations) {
            if (!executeMigrations(serviceConfig)) {
                success = false;
            }
        }

        // Step 5: Test connection
        if (!skipTests) {
            if (!testConnection(serviceConfig)) {
                success = false;
            }
        }

        return success;
    }

    /**
     * Create database
     */
    private boolean createDatabase(ServiceDatabaseConfig serviceConfig) {
        if (dryRun) {
            logger.info("[DRY-RUN] Would create database: " + serviceConfig.getDatabaseName());
            return true;
        }

        try (Connection conn = DriverManager.getConnection(
                config.getJdbcUrl(), config.getAdminUser(), config.getAdminPassword())) {
            
            // Check if database exists
            String checkSql = "SELECT 1 FROM pg_database WHERE datname = ?";
            try (PreparedStatement stmt = conn.prepareStatement(checkSql)) {
                stmt.setString(1, serviceConfig.getDatabaseName());
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    logger.warning("Database already exists: " + serviceConfig.getDatabaseName());
                    return true;
                }
            }

            // Create database
            String createSql = "CREATE DATABASE " + serviceConfig.getDatabaseName();
            try (Statement stmt = conn.createStatement()) {
                stmt.execute(createSql);
                logger.info("Database created: " + serviceConfig.getDatabaseName());
            }
            
            return true;
        } catch (SQLException e) {
            logger.error("Failed to create database: " + e.getMessage());
            errors.add("Database creation failed for " + serviceConfig.getServiceName() + ": " + e.getMessage());
            return false;
        }
    }

    /**
     * Create database user
     */
    private boolean createUser(ServiceDatabaseConfig serviceConfig) {
        if (dryRun) {
            logger.info("[DRY-RUN] Would create user: " + serviceConfig.getUsername());
            return true;
        }

        try (Connection conn = DriverManager.getConnection(
                config.getJdbcUrl(), config.getAdminUser(), config.getAdminPassword())) {
            
            // Check if user exists
            String checkSql = "SELECT 1 FROM pg_roles WHERE rolname = ?";
            boolean userExists = false;
            try (PreparedStatement stmt = conn.prepareStatement(checkSql)) {
                stmt.setString(1, serviceConfig.getUsername());
                ResultSet rs = stmt.executeQuery();
                userExists = rs.next();
            }

            if (userExists) {
                // Update password
                String alterSql = "ALTER USER " + serviceConfig.getUsername() + 
                                 " WITH PASSWORD '" + serviceConfig.getPassword() + "'";
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute(alterSql);
                    logger.info("User password updated: " + serviceConfig.getUsername());
                }
            } else {
                // Create user
                String createSql = "CREATE USER " + serviceConfig.getUsername() + 
                                  " WITH PASSWORD '" + serviceConfig.getPassword() + "'";
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute(createSql);
                    logger.info("User created: " + serviceConfig.getUsername());
                }
            }
            
            return true;
        } catch (SQLException e) {
            logger.error("Failed to create user: " + e.getMessage());
            errors.add("User creation failed for " + serviceConfig.getServiceName() + ": " + e.getMessage());
            return false;
        }
    }

    /**
     * Grant database permissions
     */
    private boolean grantPermissions(ServiceDatabaseConfig serviceConfig) {
        if (dryRun) {
            logger.info("[DRY-RUN] Would grant permissions on " + 
                       serviceConfig.getDatabaseName() + " to " + serviceConfig.getUsername());
            return true;
        }

        try (Connection conn = DriverManager.getConnection(
                config.getJdbcUrl(), config.getAdminUser(), config.getAdminPassword())) {
            
            try (Statement stmt = conn.createStatement()) {
                // Grant connect
                stmt.execute("GRANT CONNECT ON DATABASE " + serviceConfig.getDatabaseName() + 
                           " TO " + serviceConfig.getUsername());
                
                // Grant schema privileges
                stmt.execute("GRANT ALL PRIVILEGES ON DATABASE " + serviceConfig.getDatabaseName() + 
                           " TO " + serviceConfig.getUsername());
            }
            
            // Connect to the specific database to grant schema permissions
            try (Connection dbConn = DriverManager.getConnection(
                    serviceConfig.getJdbcUrl(config.getHost(), config.getPort()),
                    config.getAdminUser(), config.getAdminPassword())) {
                
                try (Statement stmt = dbConn.createStatement()) {
                    stmt.execute("GRANT ALL ON SCHEMA public TO " + serviceConfig.getUsername());
                    stmt.execute("GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO " + 
                               serviceConfig.getUsername());
                    stmt.execute("GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO " + 
                               serviceConfig.getUsername());
                    
                    // Set default privileges
                    stmt.execute("ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON TABLES TO " + 
                               serviceConfig.getUsername());
                    stmt.execute("ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON SEQUENCES TO " + 
                               serviceConfig.getUsername());
                }
            }
            
            logger.info("Permissions granted: " + serviceConfig.getUsername() + " on " + 
                       serviceConfig.getDatabaseName());
            return true;
            
        } catch (SQLException e) {
            logger.error("Failed to grant permissions: " + e.getMessage());
            errors.add("Permission grant failed for " + serviceConfig.getServiceName() + ": " + e.getMessage());
            return false;
        }
    }

    /**
     * Execute SQL migrations
     */
    private boolean executeMigrations(ServiceDatabaseConfig serviceConfig) {
        if (dryRun) {
            logger.info("[DRY-RUN] Would execute migrations for: " + serviceConfig.getServiceName());
            return true;
        }

        String migrationFile = migrationsDirectory + "/" + serviceConfig.getServiceName() + ".sql";
        File file = new File(migrationFile);
        
        if (!file.exists()) {
            logger.info("No migration file found: " + migrationFile);
            return true;
        }

        try (Connection conn = DriverManager.getConnection(
                serviceConfig.getJdbcUrl(config.getHost(), config.getPort()),
                config.getAdminUser(), config.getAdminPassword())) {
            
            // Read and execute migration file
            String sql = new String(Files.readAllBytes(file.toPath()));
            
            // Split into individual statements
            String[] statements = sql.split(";");
            try (Statement stmt = conn.createStatement()) {
                for (String statement : statements) {
                    if (!statement.trim().isEmpty()) {
                        stmt.execute(statement);
                    }
                }
            }
            
            logger.info("Migrations executed: " + serviceConfig.getServiceName());
            return true;
            
        } catch (Exception e) {
            logger.error("Failed to execute migrations: " + e.getMessage());
            errors.add("Migration failed for " + serviceConfig.getServiceName() + ": " + e.getMessage());
            return false;
        }
    }

    /**
     * Test database connection
     */
    private boolean testConnection(ServiceDatabaseConfig serviceConfig) {
        if (dryRun) {
            logger.info("[DRY-RUN] Would test connection to: " + serviceConfig.getDatabaseName());
            return true;
        }

        DatabaseConnectionInfo info = new DatabaseConnectionInfo(
            serviceConfig, config.getHost(), config.getPort());
        
        try (Connection conn = DriverManager.getConnection(
                serviceConfig.getJdbcUrl(config.getHost(), config.getPort()),
                serviceConfig.getUsername(), serviceConfig.getPassword())) {
            
            conn.isValid(10);
            info.setConnected(true);
            logger.info("Connection test passed: " + serviceConfig.getDatabaseName());
            connectionInfos.add(info);
            return true;
            
        } catch (SQLException e) {
            info.setConnected(false);
            info.setErrorMessage(e.getMessage());
            connectionInfos.add(info);
            logger.error("Connection test failed: " + serviceConfig.getDatabaseName() + " - " + e.getMessage());
            errors.add("Connection test failed for " + serviceConfig.getServiceName() + ": " + e.getMessage());
            return false;
        }
    }

    /**
     * Test admin connection
     */
    private boolean testAdminConnection() {
        try (Connection conn = DriverManager.getConnection(
                config.getJdbcUrl(), config.getAdminUser(), config.getAdminPassword())) {
            conn.isValid(10);
            logger.info("Admin connection successful");
            return true;
        } catch (SQLException e) {
            logger.error("Admin connection failed: " + e.getMessage());
            return false;
        }
    }

    /**
     * Generate output file with connection details
     */
    public void generateOutputFile(String filename) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.println("========================================");
            writer.println("DATABASE CONNECTION DETAILS");
            writer.println("========================================");
            writer.println("Environment: " + config.getEnvironment().getName());
            writer.println("Generated: " + new Date());
            writer.println();
            
            for (DatabaseConnectionInfo info : connectionInfos) {
                writer.println(info.toConfigFormat());
            }
        }
    }

    /**
     * Simple logger implementation
     */
    private static class Logger {
        private static final String INFO = "\u001B[34m[INFO]\u001B[0m";
        private static final String WARN = "\u001B[33m[WARN]\u001B[0m";
        private static final String ERROR = "\u001B[31m[ERROR]\u001B[0m";

        void info(String message) { System.out.println(INFO + " " + message); }
        void warning(String message) { System.out.println(WARN + " " + message); }
        void error(String message) { System.err.println(ERROR + " " + message); }
    }

    /**
     * Main method for standalone execution
     */
    public static void main(String[] args) {
        // Parse environment from command line
        Environment env = Environment.DEVELOPMENT;
        boolean skipMigrations = false;
        boolean skipTests = false;
        boolean dryRun = false;

        for (String arg : args) {
            if (arg.equalsIgnoreCase("development")) env = Environment.DEVELOPMENT;
            else if (arg.equalsIgnoreCase("staging")) env = Environment.STAGING;
            else if (arg.equalsIgnoreCase("production")) env = Environment.PRODUCTION;
            else if (arg.equals("--skip-migrations")) skipMigrations = true;
            else if (arg.equals("--skip-tests")) skipTests = true;
            else if (arg.equals("--dry-run")) dryRun = true;
        }

        DatabaseProvisioner provisioner = new DatabaseProvisioner(env);
        provisioner.setSkipMigrations(skipMigrations);
        provisioner.setSkipTests(skipTests);
        provisioner.setDryRun(dryRun);

        ProvisioningResult result = provisioner.provisionAll();

        // Generate output file
        try {
            String outputFile = "database-connection-details-" + env.getName() + ".txt";
            provisioner.generateOutputFile(outputFile);
            System.out.println("Connection details written to: " + outputFile);
        } catch (IOException e) {
            System.err.println("Failed to write output file: " + e.getMessage());
        }

        System.exit(result.isSuccess() ? 0 : 1);
    }
}
