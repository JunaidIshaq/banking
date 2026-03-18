package com.banking.statements.repository;

import com.banking.statements.entity.AccountStatement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for AccountStatement entity.
 */
@Repository
public interface AccountStatementRepository extends JpaRepository<AccountStatement, UUID> {

    /**
     * Find statement by statement number.
     */
    Optional<AccountStatement> findByStatementNumber(String statementNumber);

    /**
     * Find all statements for an account within a date range.
     */
    List<AccountStatement> findByAccountIdAndStartDateGreaterThanEqualAndEndDateLessThanEqual(
            UUID accountId, LocalDate startDate, LocalDate endDate);

    /**
     * Find all statements for an account.
     */
    List<AccountStatement> findByAccountIdOrderByGeneratedAtDesc(UUID accountId);

    /**
     * Find all statements for a user.
     */
    List<AccountStatement> findByUserIdOrderByGeneratedAtDesc(UUID userId);

    /**
     * Find the latest statement for an account before a given date.
     */
    @Query("SELECT s FROM AccountStatement s WHERE s.accountId = :accountId AND s.endDate < :endDate ORDER BY s.endDate DESC LIMIT 1")
    Optional<AccountStatement> findLatestStatementBeforeDate(
            @Param("accountId") UUID accountId,
            @Param("endDate") LocalDate endDate);

    /**
     * Check if a statement exists for the given account and date range.
     */
    boolean existsByAccountIdAndStartDateAndEndDate(
            UUID accountId, LocalDate startDate, LocalDate endDate);
}
