package com.banking.statements.repository;

import com.banking.statements.entity.StatementTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository interface for StatementTransaction entity.
 */
@Repository
public interface StatementTransactionRepository extends JpaRepository<StatementTransaction, UUID> {

    /**
     * Find all transactions for a statement.
     */
    List<StatementTransaction> findByAccountStatementIdOrderByTransactionDateAsc(UUID statementId);

    /**
     * Find transactions by transaction ID.
     */
    List<StatementTransaction> findByTransactionId(String transactionId);
}
