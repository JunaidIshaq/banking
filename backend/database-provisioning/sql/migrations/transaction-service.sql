-- =============================================================================
-- Transaction Service Database Migration
-- =============================================================================
-- Service: transaction-service
-- Database: banking_transaction_db / staging_transaction_db / prod_transaction_db
-- Description: Transaction processing database
-- =============================================================================

-- Create extensions
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Create transaction types
CREATE TABLE IF NOT EXISTS transaction_types (
    id SERIAL PRIMARY KEY,
    name VARCHAR(30) UNIQUE NOT NULL,
    description VARCHAR(100),
    category VARCHAR(30),
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Insert default transaction types
INSERT INTO transaction_types (name, description, category) VALUES 
    ('DEPOSIT', 'Cash deposit', 'CREDIT'),
    ('WITHDRAWAL', 'Cash withdrawal', 'DEBIT'),
    ('TRANSFER', 'Account transfer', 'TRANSFER'),
    ('PAYMENT', 'Bill payment', 'PAYMENT'),
    ('PURCHASE', 'Purchase transaction', 'DEBIT'),
    ('REFUND', 'Transaction refund', 'CREDIT'),
    ('FEE', 'Service fee', 'DEBIT'),
    ('INTEREST', 'Interest credit', 'CREDIT')
ON CONFLICT (name) DO NOTHING;

-- Create transaction channels
CREATE TABLE IF NOT EXISTS transaction_channels (
    id SERIAL PRIMARY KEY,
    name VARCHAR(30) UNIQUE NOT NULL,
    description VARCHAR(100),
    is_active BOOLEAN DEFAULT true
);

INSERT INTO transaction_channels (name, description) VALUES 
    ('BRANCH', 'Branch counter'),
    ('ATM', 'ATM machine'),
    ('ONLINE', 'Online banking'),
    ('MOBILE', 'Mobile app'),
    ('API', 'API/External'),
    ('POS', 'Point of Sale')
ON CONFLICT (name) DO NOTHING;

-- Create transactions table
CREATE TABLE IF NOT EXISTS transactions (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    account_id UUID NOT NULL,
    transaction_type_id INTEGER NOT NULL REFERENCES transaction_types(id),
    channel_id INTEGER REFERENCES transaction_channels(id),
    amount DECIMAL(15,2) NOT NULL,
    currency VARCHAR(3) DEFAULT 'PKR',
    exchange_rate DECIMAL(10,6) DEFAULT 1.0,
    balance_before DECIMAL(15,2) NOT NULL,
    balance_after DECIMAL(15,2) NOT NULL,
    status VARCHAR(20) DEFAULT 'PENDING',
    description TEXT,
    recipient_account_id UUID,
    recipient_bank_code VARCHAR(20),
    beneficiary_name VARCHAR(100),
    payment_method VARCHAR(20),
    merchant_name VARCHAR(100),
    location VARCHAR(200),
    ip_address VARCHAR(45),
    device_id VARCHAR(100),
    initiated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    processed_at TIMESTAMP,
    completed_at TIMESTAMP,
    failed_at TIMESTAMP,
    failure_reason TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create transaction audit log
CREATE TABLE IF NOT EXISTS transaction_audit (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    transaction_id UUID NOT NULL,
    action VARCHAR(50) NOT NULL,
    previous_status VARCHAR(20),
    new_status VARCHAR(20),
    performed_by VARCHAR(100),
    ip_address VARCHAR(45),
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create recurring transactions
CREATE TABLE IF NOT EXISTS recurring_transactions (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    account_id UUID NOT NULL,
    transaction_type_id INTEGER NOT NULL REFERENCES transaction_types(id),
    amount DECIMAL(15,2) NOT NULL,
    frequency VARCHAR(20) NOT NULL,
    next_execution_date DATE NOT NULL,
    end_date DATE,
    recipient_account_id UUID,
    beneficiary_name VARCHAR(100),
    description TEXT,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create transaction limits
CREATE TABLE IF NOT EXISTS transaction_limits (
    id SERIAL PRIMARY KEY,
    channel_id INTEGER REFERENCES transaction_channels(id),
    transaction_type_id INTEGER REFERENCES transaction_types(id),
    daily_limit DECIMAL(15,2),
    monthly_limit DECIMAL(15,2),
    per_transaction_limit DECIMAL(15,2),
    min_amount DECIMAL(15,2) DEFAULT 0,
    currency VARCHAR(3) DEFAULT 'PKR',
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for performance
CREATE INDEX idx_transactions_account_id ON transactions(account_id);
CREATE INDEX idx_transactions_reference ON transactions(transaction_reference);
CREATE INDEX idx_transactions_status ON transactions(status);
CREATE INDEX idx_transactions_initiated_at ON transactions(initiated_at);
CREATE INDEX idx_transactions_processed_at ON transactions(processed_at);
CREATE INDEX idx_transaction_audit_transaction_id ON transaction_audit(transaction_id);
CREATE INDEX idx_recurring_transactions_next_date ON recurring_transactions(next_execution_date);
CREATE INDEX idx_recurring_transactions_is_active ON recurring_transactions(is_active);

-- Create trigger for updated_at
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_transactions_updated_at 
    BEFORE UPDATE ON transactions 
    FOR EACH ROW 
    EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_recurring_transactions_updated_at 
    BEFORE UPDATE ON recurring_transactions 
    FOR EACH ROW 
    EXECUTE FUNCTION update_updated_at_column();

-- Comments
COMMENT ON TABLE transactions IS 'Main transaction table for all banking transactions';
COMMENT ON TABLE transaction_types IS 'Types of transactions supported';
COMMENT ON TABLE transaction_channels IS 'Channels through which transactions can be initiated';
COMMENT ON TABLE transaction_audit IS 'Audit trail for transaction status changes';
COMMENT ON TABLE recurring_transactions IS 'Scheduled recurring transactions';
