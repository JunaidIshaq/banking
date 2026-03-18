package com.banking.statements;

import com.banking.statements.entity.AccountStatement;
import com.banking.statements.entity.AccountStatement.StatementType;
import com.banking.statements.entity.StatementTransaction;
import com.banking.statements.entity.StatementTransaction.TransactionType;
import com.banking.statements.repository.AccountStatementRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataLoader implements CommandLineRunner {

    private final AccountStatementRepository accountStatementRepository;

    @Override
    public void run(String... args) {
        if (accountStatementRepository.count() == 0) {
            log.info("Loading dummy data for account-statement-service...");
            
            List<AccountStatement> statements = new ArrayList<>();
            
            // Statements for John Doe (accountId: 1)
            statements.addAll(createStatementsForAccount(
                UUID.randomUUID(), "ACC-11111111-001", "John Doe", UUID.randomUUID(),
                new BigDecimal("10000.00"), LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31),
                new BigDecimal("12500.00"), StatementType.MONTHLY
            ));
            
            statements.addAll(createStatementsForAccount(
                UUID.randomUUID(), "ACC-11111111-001", "John Doe", UUID.randomUUID(),
                new BigDecimal("12500.00"), LocalDate.of(2026, 2, 1), LocalDate.of(2026, 2, 28),
                new BigDecimal("10500.00"), StatementType.MONTHLY
            ));
            
            // Statements for Jane Smith (accountId: 2)
            statements.addAll(createStatementsForAccount(
                UUID.randomUUID(), "ACC-22222222-001", "Jane Smith", UUID.randomUUID(),
                new BigDecimal("50000.00"), LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31),
                new BigDecimal("52000.00"), StatementType.MONTHLY
            ));
            
            statements.addAll(createStatementsForAccount(
                UUID.randomUUID(), "ACC-22222222-001", "Jane Smith", UUID.randomUUID(),
                new BigDecimal("52000.00"), LocalDate.of(2026, 2, 1), LocalDate.of(2026, 2, 28),
                new BigDecimal("48000.00"), StatementType.MONTHLY
            ));
            
            // Statements for Bob Wilson (accountId: 3)
            statements.addAll(createStatementsForAccount(
                UUID.randomUUID(), "ACC-33333333-001", "Bob Wilson", UUID.randomUUID(),
                new BigDecimal("15000.00"), LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31),
                new BigDecimal("17500.00"), StatementType.MONTHLY
            ));
            
            // Statements for Alice Johnson (accountId: 4)
            statements.addAll(createStatementsForAccount(
                UUID.randomUUID(), "ACC-44444444-001", "Alice Johnson", UUID.randomUUID(),
                new BigDecimal("100000.00"), LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31),
                new BigDecimal("95000.00"), StatementType.MONTHLY
            ));
            
            statements.addAll(createStatementsForAccount(
                UUID.randomUUID(), "ACC-44444444-001", "Alice Johnson", UUID.randomUUID(),
                new BigDecimal("95000.00"), LocalDate.of(2026, 2, 1), LocalDate.of(2026, 2, 28),
                new BigDecimal("98000.00"), StatementType.MONTHLY
            ));
            
            // Statements for Charlie Brown (accountId: 5) - Inactive
            statements.addAll(createStatementsForAccount(
                UUID.randomUUID(), "ACC-55555555-001", "Charlie Brown", UUID.randomUUID(),
                new BigDecimal("5000.00"), LocalDate.of(2025, 12, 1), LocalDate.of(2025, 12, 31),
                new BigDecimal("4500.00"), StatementType.MONTHLY
            ));
            
            // Statements for Diana Prince (accountId: 6)
            statements.addAll(createStatementsForAccount(
                UUID.randomUUID(), "ACC-66666666-001", "Diana Prince", UUID.randomUUID(),
                new BigDecimal("75000.00"), LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31),
                new BigDecimal("80000.00"), StatementType.MONTHLY
            ));
            
            statements.addAll(createStatementsForAccount(
                UUID.randomUUID(), "ACC-66666666-001", "Diana Prince", UUID.randomUUID(),
                new BigDecimal("80000.00"), LocalDate.of(2026, 2, 1), LocalDate.of(2026, 2, 28),
                new BigDecimal("82000.00"), StatementType.MONTHLY
            ));
            
            // Statements for Edward Norton (accountId: 7)
            statements.addAll(createStatementsForAccount(
                UUID.randomUUID(), "ACC-77777777-001", "Edward Norton", UUID.randomUUID(),
                new BigDecimal("8000.00"), LocalDate.of(2026, 2, 1), LocalDate.of(2026, 2, 28),
                new BigDecimal("8200.00"), StatementType.MONTHLY
            ));
            
            // Statements for Fiona Gallagher (accountId: 8)
            statements.addAll(createStatementsForAccount(
                UUID.randomUUID(), "ACC-88888888-001", "Fiona Gallagher", UUID.randomUUID(),
                new BigDecimal("12000.00"), LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31),
                new BigDecimal("13500.00"), StatementType.MONTHLY
            ));
            
            // Statements for George Martin (accountId: 9)
            statements.addAll(createStatementsForAccount(
                UUID.randomUUID(), "ACC-99999999-001", "George Martin", UUID.randomUUID(),
                new BigDecimal("25000.00"), LocalDate.of(2025, 6, 1), LocalDate.of(2025, 6, 30),
                new BigDecimal("23000.00"), StatementType.MONTHLY
            ));
            
            accountStatementRepository.saveAll(statements);
            log.info("Successfully loaded {} account statements with {} transactions", 
                statements.size(), statements.stream().mapToInt(s -> s.getTransactions().size()).sum());
        } else {
            log.info("Account statements already exist in database, skipping data load");
        }
    }
    
    private List<AccountStatement> createStatementsForAccount(
            UUID accountId, String accountNumber, String accountHolderName, UUID userId,
            BigDecimal openingBalance, LocalDate startDate, LocalDate endDate,
            BigDecimal closingBalance, StatementType statementType) {
        
        List<AccountStatement> statements = new ArrayList<>();
        
        // Create monthly statement
        AccountStatement statement = AccountStatement.builder()
            .statementNumber("STMT-" + accountId + "-" + startDate.getYear() + String.format("%02d", startDate.getMonthValue()))
            .accountId(accountId)
            .accountNumber(accountNumber)
            .accountHolderName(accountHolderName)
            .userId(userId)
            .statementType(statementType)
            .startDate(startDate)
            .endDate(endDate)
            .openingBalance(openingBalance)
            .closingBalance(closingBalance)
            .totalCredits(closingBalance.subtract(openingBalance).max(BigDecimal.ZERO))
            .totalDebits(openingBalance.subtract(closingBalance).max(BigDecimal.ZERO))
            .generatedAt(LocalDateTime.now().minusDays(1))
            .transactions(new ArrayList<>())
            .build();
        
        // Create transactions for the statement
        List<StatementTransaction> transactions = createTransactionsForStatement(statement, openingBalance);
        statement.setTransactions(transactions);
        
        statements.add(statement);
        
        // Add quarterly statement if it's a January statement
        if (startDate.getMonthValue() == 1) {
            AccountStatement quarterly = AccountStatement.builder()
                .statementNumber("STMT-" + accountId + "-Q1-" + startDate.getYear())
                .accountId(accountId)
                .accountNumber(accountNumber)
                .accountHolderName(accountHolderName)
                .userId(userId)
                .statementType(StatementType.QUARTERLY)
                .startDate(LocalDate.of(startDate.getYear(), 1, 1))
                .endDate(LocalDate.of(startDate.getYear(), 3, 31))
                .openingBalance(openingBalance)
                .closingBalance(closingBalance)
                .totalCredits(closingBalance.subtract(openingBalance).max(BigDecimal.ZERO))
                .totalDebits(openingBalance.subtract(closingBalance).max(BigDecimal.ZERO))
                .generatedAt(LocalDateTime.now().minusDays(1))
                .transactions(new ArrayList<>())
                .build();
            statements.add(quarterly);
        }
        
        return statements;
    }
    
    private List<StatementTransaction> createTransactionsForStatement(AccountStatement statement, BigDecimal initialBalance) {
        List<StatementTransaction> transactions = new ArrayList<>();
        BigDecimal runningBalance = initialBalance;
        
        // Create 3-8 transactions per statement
        int numTransactions = 3 + (int)(Math.random() * 6);
        
        for (int i = 0; i < numTransactions; i++) {
            boolean isCredit = Math.random() > 0.5;
            BigDecimal amount = new BigDecimal(String.format("%.2f", 100 + Math.random() * 2000));
            
            if (isCredit) {
                runningBalance = runningBalance.add(amount);
            } else {
                runningBalance = runningBalance.subtract(amount);
            }
            
            StatementTransaction txn = StatementTransaction.builder()
                .accountStatement(statement)
                .transactionId("TXN-" + System.currentTimeMillis() + "-" + i)
                .transactionDate(statement.getStartDate().plusDays((long)(Math.random() * statement.getStartDate().until(statement.getEndDate()).getDays())).atStartOfDay())
                .transactionType(isCredit ? TransactionType.CREDIT : TransactionType.DEBIT)
                .amount(amount)
                .balanceAfterTransaction(runningBalance)
                .description(isCredit ? "Credit Transfer" : "Debit Payment")
                .referenceNumber("REF-" + System.currentTimeMillis() + "-" + i)
                .counterpartyAccount(isCredit ? "ACC-99999999-999" : "ACC-88888888-888")
                .counterpartyName(isCredit ? "Various Sources" : "Various Merchants")
                .build();
            
            transactions.add(txn);
        }
        
        // Sort by date
        transactions.sort((a, b) -> a.getTransactionDate().compareTo(b.getTransactionDate()));
        
        return transactions;
    }
}
