package com.banking.statements.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entity representing a transaction within an account statement.
 */
@Entity
@Table(name = "statement_transactions")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatementTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_statement_id", nullable = false)
    private AccountStatement accountStatement;

    @Column(name = "transaction_id")
    private String transactionId;

    @Column(name = "transaction_date", nullable = false)
    private LocalDateTime transactionDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false)
    private TransactionType transactionType;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(name = "balance_after_transaction", nullable = false)
    private BigDecimal balanceAfterTransaction;

    private String description;

    @Column(name = "reference_number")
    private String referenceNumber;

    @Column(name = "counterparty_account")
    private String counterpartyAccount;

    @Column(name = "counterparty_name")
    private String counterpartyName;

    /**
     * Transaction type enumeration.
     */
    public enum TransactionType {
        CREDIT,
        DEBIT
    }
}
