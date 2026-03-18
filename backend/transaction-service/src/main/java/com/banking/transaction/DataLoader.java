package com.banking.transaction;

import com.banking.common.dto.TransactionDto;
import com.banking.transaction.entity.Transaction;
import com.banking.transaction.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataLoader implements CommandLineRunner {

    private final TransactionRepository transactionRepository;

    @Override
    public void run(String... args) {
        if (transactionRepository.count() == 0) {
            log.info("Loading dummy data for transaction-service...");
            List<Transaction> transactions = Arrays.asList(
                // Transactions for ACC-001-2024-0001 (John Doe)
                Transaction.builder()
                    .transactionId(UUID.randomUUID().toString())
                    .accountNumber("ACC-001-2024-0001")
                    .type(TransactionDto.TransactionType.DEPOSIT)
                    .amount(new BigDecimal("5000.00"))
                    .description("Salary Deposit")
                    .status(TransactionDto.TransactionStatus.COMPLETED)
                    .createdAt(LocalDateTime.now().minusDays(30))
                    .build(),
                Transaction.builder()
                    .transactionId(UUID.randomUUID().toString())
                    .accountNumber("ACC-001-2024-0001")
                    .type(TransactionDto.TransactionType.WITHDRAWAL)
                    .amount(new BigDecimal("500.00"))
                    .description("ATM Withdrawal")
                    .status(TransactionDto.TransactionStatus.COMPLETED)
                    .createdAt(LocalDateTime.now().minusDays(25))
                    .build(),
                Transaction.builder()
                    .transactionId(UUID.randomUUID().toString())
                    .accountNumber("ACC-001-2024-0001")
                    .type(TransactionDto.TransactionType.TRANSFER)
                    .amount(new BigDecimal("1000.00"))
                    .description("Transfer to ACC-001-2024-0002")
                    .status(TransactionDto.TransactionStatus.COMPLETED)
                    .createdAt(LocalDateTime.now().minusDays(20))
                    .build(),
                Transaction.builder()
                    .transactionId(UUID.randomUUID().toString())
                    .accountNumber("ACC-001-2024-0001")
                    .type(TransactionDto.TransactionType.PAYMENT)
                    .amount(new BigDecimal("150.00"))
                    .description("Utility Bill Payment")
                    .status(TransactionDto.TransactionStatus.COMPLETED)
                    .createdAt(LocalDateTime.now().minusDays(15))
                    .build(),
                Transaction.builder()
                    .transactionId(UUID.randomUUID().toString())
                    .accountNumber("ACC-001-2024-0001")
                    .type(TransactionDto.TransactionType.DEPOSIT)
                    .amount(new BigDecimal("2500.00"))
                    .description("Bonus Deposit")
                    .status(TransactionDto.TransactionStatus.PENDING)
                    .createdAt(LocalDateTime.now().minusDays(2))
                    .build(),
                
                // Transactions for ACC-001-2024-0002 (Jane Smith)
                Transaction.builder()
                    .transactionId(UUID.randomUUID().toString())
                    .accountNumber("ACC-001-2024-0002")
                    .type(TransactionDto.TransactionType.DEPOSIT)
                    .amount(new BigDecimal("10000.00"))
                    .description("Salary Deposit")
                    .status(TransactionDto.TransactionStatus.COMPLETED)
                    .createdAt(LocalDateTime.now().minusDays(28))
                    .build(),
                Transaction.builder()
                    .transactionId(UUID.randomUUID().toString())
                    .accountNumber("ACC-001-2024-0002")
                    .type(TransactionDto.TransactionType.WITHDRAWAL)
                    .amount(new BigDecimal("2000.00"))
                    .description("Online Shopping")
                    .status(TransactionDto.TransactionStatus.COMPLETED)
                    .createdAt(LocalDateTime.now().minusDays(22))
                    .build(),
                Transaction.builder()
                    .transactionId(UUID.randomUUID().toString())
                    .accountNumber("ACC-001-2024-0002")
                    .type(TransactionDto.TransactionType.TRANSFER)
                    .amount(new BigDecimal("500.00"))
                    .description("Transfer to ACC-002-2024-0001")
                    .status(TransactionDto.TransactionStatus.COMPLETED)
                    .createdAt(LocalDateTime.now().minusDays(18))
                    .build(),
                    
                // Transactions for ACC-002-2024-0001 (Bob Wilson)
                Transaction.builder()
                    .transactionId(UUID.randomUUID().toString())
                    .accountNumber("ACC-002-2024-0001")
                    .type(TransactionDto.TransactionType.DEPOSIT)
                    .amount(new BigDecimal("3000.00"))
                    .description("Freelance Payment")
                    .status(TransactionDto.TransactionStatus.COMPLETED)
                    .createdAt(LocalDateTime.now().minusDays(27))
                    .build(),
                Transaction.builder()
                    .transactionId(UUID.randomUUID().toString())
                    .accountNumber("ACC-002-2024-0001")
                    .type(TransactionDto.TransactionType.PAYMENT)
                    .amount(new BigDecimal("200.00"))
                    .description("Subscription Services")
                    .status(TransactionDto.TransactionStatus.COMPLETED)
                    .createdAt(LocalDateTime.now().minusDays(21))
                    .build(),
                Transaction.builder()
                    .transactionId(UUID.randomUUID().toString())
                    .accountNumber("ACC-002-2024-0001")
                    .type(TransactionDto.TransactionType.WITHDRAWAL)
                    .amount(new BigDecimal("800.00"))
                    .description("ATM Withdrawal")
                    .status(TransactionDto.TransactionStatus.FAILED)
                    .createdAt(LocalDateTime.now().minusDays(10))
                    .build(),
                    
                // Transactions for ACC-002-2024-0002 (Alice Johnson)
                Transaction.builder()
                    .transactionId(UUID.randomUUID().toString())
                    .accountNumber("ACC-002-2024-0002")
                    .type(TransactionDto.TransactionType.DEPOSIT)
                    .amount(new BigDecimal("50000.00"))
                    .description("Investment Returns")
                    .status(TransactionDto.TransactionStatus.COMPLETED)
                    .createdAt(LocalDateTime.now().minusDays(60))
                    .build(),
                Transaction.builder()
                    .transactionId(UUID.randomUUID().toString())
                    .accountNumber("ACC-002-2024-0002")
                    .type(TransactionDto.TransactionType.TRANSFER)
                    .amount(new BigDecimal("10000.00"))
                    .description("Transfer to External Account")
                    .status(TransactionDto.TransactionStatus.COMPLETED)
                    .createdAt(LocalDateTime.now().minusDays(45))
                    .build(),
                Transaction.builder()
                    .transactionId(UUID.randomUUID().toString())
                    .accountNumber("ACC-002-2024-0002")
                    .type(TransactionDto.TransactionType.PAYMENT)
                    .amount(new BigDecimal("5000.00"))
                    .description("Credit Card Payment")
                    .status(TransactionDto.TransactionStatus.COMPLETED)
                    .createdAt(LocalDateTime.now().minusDays(30))
                    .build(),
                    
                // Transactions for ACC-003-2024-0001 (Charlie Brown - Inactive)
                Transaction.builder()
                    .transactionId(UUID.randomUUID().toString())
                    .accountNumber("ACC-003-2024-0001")
                    .type(TransactionDto.TransactionType.WITHDRAWAL)
                    .amount(new BigDecimal("100.00"))
                    .description("ATM Withdrawal")
                    .status(TransactionDto.TransactionStatus.COMPLETED)
                    .createdAt(LocalDateTime.now().minusDays(40))
                    .build(),
                Transaction.builder()
                    .transactionId(UUID.randomUUID().toString())
                    .accountNumber("ACC-003-2024-0001")
                    .type(TransactionDto.TransactionType.DEPOSIT)
                    .amount(new BigDecimal("500.00"))
                    .description("Cash Deposit")
                    .status(TransactionDto.TransactionStatus.CANCELLED)
                    .createdAt(LocalDateTime.now().minusDays(35))
                    .build(),
                    
                // Transactions for ACC-004-2024-0001 (Diana Prince)
                Transaction.builder()
                    .transactionId(UUID.randomUUID().toString())
                    .accountNumber("ACC-004-2024-0001")
                    .type(TransactionDto.TransactionType.DEPOSIT)
                    .amount(new BigDecimal("25000.00"))
                    .description("Salary Deposit")
                    .status(TransactionDto.TransactionStatus.COMPLETED)
                    .createdAt(LocalDateTime.now().minusDays(29))
                    .build(),
                Transaction.builder()
                    .transactionId(UUID.randomUUID().toString())
                    .accountNumber("ACC-004-2024-0001")
                    .type(TransactionDto.TransactionType.PAYMENT)
                    .amount(new BigDecimal("5000.00"))
                    .description("Insurance Premium")
                    .status(TransactionDto.TransactionStatus.COMPLETED)
                    .createdAt(LocalDateTime.now().minusDays(25))
                    .build(),
                Transaction.builder()
                    .transactionId(UUID.randomUUID().toString())
                    .accountNumber("ACC-004-2024-0001")
                    .type(TransactionDto.TransactionType.TRANSFER)
                    .amount(new BigDecimal("15000.00"))
                    .description("Investment Transfer")
                    .status(TransactionDto.TransactionStatus.PENDING)
                    .createdAt(LocalDateTime.now().minusDays(3))
                    .build(),
                    
                // More transactions for variety
                Transaction.builder()
                    .transactionId(UUID.randomUUID().toString())
                    .accountNumber("ACC-005-2024-0001")
                    .type(TransactionDto.TransactionType.DEPOSIT)
                    .amount(new BigDecimal("1000.00"))
                    .description("Initial Deposit")
                    .status(TransactionDto.TransactionStatus.PENDING)
                    .createdAt(LocalDateTime.now().minusDays(1))
                    .build(),
                Transaction.builder()
                    .transactionId(UUID.randomUUID().toString())
                    .accountNumber("ACC-006-2024-0001")
                    .type(TransactionDto.TransactionType.DEPOSIT)
                    .amount(new BigDecimal("3500.00"))
                    .description("Salary Deposit")
                    .status(TransactionDto.TransactionStatus.COMPLETED)
                    .createdAt(LocalDateTime.now().minusDays(27))
                    .build(),
                Transaction.builder()
                    .transactionId(UUID.randomUUID().toString())
                    .accountNumber("ACC-007-2024-0001")
                    .type(TransactionDto.TransactionType.DEPOSIT)
                    .amount(new BigDecimal("15000.00"))
                    .description("Savings Deposit")
                    .status(TransactionDto.TransactionStatus.COMPLETED)
                    .createdAt(LocalDateTime.now().minusDays(15))
                    .build(),
                Transaction.builder()
                    .transactionId(UUID.randomUUID().toString())
                    .accountNumber("ACC-008-2024-0001")
                    .type(TransactionDto.TransactionType.DEPOSIT)
                    .amount(new BigDecimal("50000.00"))
                    .description("Business Income")
                    .status(TransactionDto.TransactionStatus.COMPLETED)
                    .createdAt(LocalDateTime.now().minusDays(10))
                    .build(),
                Transaction.builder()
                    .transactionId(UUID.randomUUID().toString())
                    .accountNumber("ACC-008-2024-0001")
                    .type(TransactionDto.TransactionType.PAYMENT)
                    .amount(new BigDecimal("25000.00"))
                    .description("Equipment Purchase")
                    .status(TransactionDto.TransactionStatus.COMPLETED)
                    .createdAt(LocalDateTime.now().minusDays(5))
                    .build()
            );
            
            transactionRepository.saveAll(transactions);
            log.info("Successfully loaded {} transactions", transactions.size());
        } else {
            log.info("Transactions already exist in database, skipping data load");
        }
    }
}
