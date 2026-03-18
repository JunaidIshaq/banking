package com.banking.statements.service;

import com.banking.statements.dto.AccountInfo;
import com.banking.statements.dto.StatementRequest;
import com.banking.statements.dto.StatementResponse;
import com.banking.statements.entity.AccountStatement;
import com.banking.statements.entity.StatementTransaction;
import com.banking.statements.repository.AccountStatementRepository;
import com.banking.statements.repository.StatementTransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service layer for account statement operations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class StatementService {

    private final AccountStatementRepository accountStatementRepository;
    private final StatementTransactionRepository statementTransactionRepository;

    /**
     * Generate an account statement for a given date range.
     */
    @Transactional
    public StatementResponse generateStatement(StatementRequest request) {
        log.info("Generating statement for account {} from {} to {}",
                request.getAccountNumber(), request.getStartDate(), request.getEndDate());

        // Validate date range
        validateDateRange(request.getStartDate(), request.getEndDate());

        // Check if statement already exists
        Optional<AccountStatement> existingStatement = accountStatementRepository
                .findByAccountIdAndStartDateGreaterThanEqualAndEndDateLessThanEqual(
                        request.getAccountId(), request.getStartDate(), request.getEndDate())
                .stream()
                .findFirst();

        if (existingStatement.isPresent()) {
            log.info("Statement already exists for the given date range, returning existing statement");
            return StatementResponse.fromEntity(existingStatement.get());
        }

        // Get account info (simulated - in production, this would call account-service)
        AccountInfo accountInfo = getAccountInfo(request);

        // Get opening balance (balance before the start date)
        BigDecimal openingBalance = calculateOpeningBalance(request.getAccountId(), request.getStartDate());

        // Get transactions for the date range (simulated - in production, this would call transaction-service)
        List<StatementTransaction> transactions = getTransactionsForDateRange(
                request.getAccountId(), request.getAccountNumber(), 
                request.getStartDate(), request.getEndDate());

        // Calculate totals
        BigDecimal totalCredits = BigDecimal.ZERO;
        BigDecimal totalDebits = BigDecimal.ZERO;

        for (StatementTransaction tx : transactions) {
            if (tx.getTransactionType() == StatementTransaction.TransactionType.CREDIT) {
                totalCredits = totalCredits.add(tx.getAmount());
            } else {
                totalDebits = totalDebits.add(tx.getAmount());
            }
        }

        // Calculate closing balance
        BigDecimal closingBalance = openingBalance.add(totalCredits).subtract(totalDebits);

        // Create the statement
        AccountStatement statement = AccountStatement.builder()
                .statementNumber(generateStatementNumber())
                .accountId(request.getAccountId())
                .accountNumber(request.getAccountNumber())
                .accountHolderName(request.getAccountHolderName() != null ? 
                        request.getAccountHolderName() : accountInfo.getAccountHolderName())
                .userId(accountInfo.getUserId())
                .statementType(request.getStatementType() != null ? 
                        request.getStatementType() : AccountStatement.StatementType.CUSTOM)
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .openingBalance(openingBalance)
                .closingBalance(closingBalance)
                .totalCredits(totalCredits)
                .totalDebits(totalDebits)
                .generatedAt(LocalDateTime.now())
                .transactions(transactions)
                .build();

        // Save transactions with statement reference
        for (StatementTransaction tx : transactions) {
            tx.setAccountStatement(statement);
        }

        // Save the statement
        AccountStatement savedStatement = accountStatementRepository.save(statement);
        
        log.info("Statement generated successfully with ID: {}", savedStatement.getId());
        
        return StatementResponse.fromEntity(savedStatement);
    }

    /**
     * Get statement by ID.
     */
    public Optional<StatementResponse> getStatementById(UUID id) {
        return accountStatementRepository.findById(id)
                .map(StatementResponse::fromEntity);
    }

    /**
     * Get all statements for an account.
     */
    public List<StatementResponse> getStatementsByAccountId(UUID accountId) {
        return accountStatementRepository.findByAccountIdOrderByGeneratedAtDesc(accountId)
                .stream()
                .map(StatementResponse::fromEntity)
                .toList();
    }

    /**
     * Get statements for an account within a date range.
     */
    public List<StatementResponse> getStatementsByDateRange(UUID accountId, LocalDate startDate, LocalDate endDate) {
        return accountStatementRepository
                .findByAccountIdAndStartDateGreaterThanEqualAndEndDateLessThanEqual(
                        accountId, startDate, endDate)
                .stream()
                .map(StatementResponse::fromEntity)
                .toList();
    }

    /**
     * Validate date range.
     */
    private void validateDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date must be before or equal to end date");
        }
        if (startDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Start date cannot be in the future");
        }
    }

    /**
     * Calculate opening balance for the statement period.
     * In production, this would query the transaction service.
     */
    private BigDecimal calculateOpeningBalance(UUID accountId, LocalDate startDate) {
        // Find the latest statement before the start date
        Optional<AccountStatement> previousStatement = 
                accountStatementRepository.findLatestStatementBeforeDate(accountId, startDate);
        
        if (previousStatement.isPresent()) {
            return previousStatement.get().getClosingBalance();
        }
        
        // If no previous statement, assume zero balance
        // In production, this would query the account service for actual balance
        return BigDecimal.ZERO;
    }

    /**
     * Get account info.
     * In production, this would call the account-service via REST.
     */
    private AccountInfo getAccountInfo(StatementRequest request) {
        // Simulated account info - in production, this would call account-service
        return AccountInfo.builder()
                .id(request.getAccountId())
                .accountNumber(request.getAccountNumber())
                .accountHolderName(request.getAccountHolderName() != null ? 
                        request.getAccountHolderName() : "Account Holder")
                .balance(BigDecimal.ZERO)
                .currency("USD")
                .accountType("SAVINGS")
                .status("ACTIVE")
                .userId(UUID.randomUUID())
                .build();
    }

    /**
     * Get transactions for date range.
     * In production, this would call the transaction-service via REST.
     */
    private List<StatementTransaction> getTransactionsForDateRange(
            UUID accountId, String accountNumber,
            LocalDate startDate, LocalDate endDate) {
        
        // Simulated transactions - in production, this would call transaction-service
        // For now, return empty list. The service would fetch actual transactions
        // and convert them to StatementTransaction entities
        
        return List.of();
    }

    /**
     * Generate a unique statement number.
     */
    private String generateStatementNumber() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String uuid = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return String.format("STMT-%s-%s", timestamp, uuid);
    }
}
