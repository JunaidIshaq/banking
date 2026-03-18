package com.banking.account;

import com.banking.account.entity.Account;
import com.banking.account.repository.AccountRepository;
import com.banking.common.dto.AccountDto;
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

    private final AccountRepository accountRepository;

    @Override
    public void run(String... args) {
        if (accountRepository.count() == 0) {
            log.info("Loading dummy data for account-service...");
            List<Account> accounts = Arrays.asList(
                Account.builder()
                    .id(UUID.randomUUID())
                    .accountNumber("ACC-001-2024-0001")
                    .accountHolderName("John Doe")
                    .balance(new BigDecimal("15000.00"))
                    .currency("USD")
                    .accountType(AccountDto.AccountType.CHECKING)
                    .accountTypeId(2)
                    .status(AccountDto.AccountStatus.ACTIVE)
                    .userId(UUID.randomUUID())
                    .createdAt(LocalDateTime.now().minusMonths(6))
                    .updatedAt(LocalDateTime.now().minusMonths(6))
                    .build(),
                Account.builder()
                    .id(UUID.randomUUID())
                    .accountNumber("ACC-001-2024-0002")
                    .accountHolderName("Jane Smith")
                    .balance(new BigDecimal("25000.50"))
                    .currency("USD")
                    .accountType(AccountDto.AccountType.SAVINGS)
                    .accountTypeId(1)
                    .status(AccountDto.AccountStatus.ACTIVE)
                    .userId(UUID.randomUUID())
                    .createdAt(LocalDateTime.now().minusMonths(5))
                    .updatedAt(LocalDateTime.now().minusMonths(5))
                    .build(),
                Account.builder()
                    .id(UUID.randomUUID())
                    .accountNumber("ACC-002-2024-0001")
                    .accountHolderName("Bob Wilson")
                    .balance(new BigDecimal("5000.00"))
                    .currency("USD")
                    .accountType(AccountDto.AccountType.CHECKING)
                    .accountTypeId(2)
                    .status(AccountDto.AccountStatus.ACTIVE)
                    .userId(UUID.randomUUID())
                    .createdAt(LocalDateTime.now().minusMonths(4))
                    .updatedAt(LocalDateTime.now().minusMonths(4))
                    .build(),
                Account.builder()
                    .id(UUID.randomUUID())
                    .accountNumber("ACC-002-2024-0002")
                    .accountHolderName("Alice Johnson")
                    .balance(new BigDecimal("75000.25"))
                    .currency("EUR")
                    .accountType(AccountDto.AccountType.SAVINGS)
                    .accountTypeId(1)
                    .status(AccountDto.AccountStatus.ACTIVE)
                    .userId(UUID.randomUUID())
                    .createdAt(LocalDateTime.now().minusMonths(3))
                    .updatedAt(LocalDateTime.now().minusMonths(3))
                    .build(),
                Account.builder()
                    .id(UUID.randomUUID())
                    .accountNumber("ACC-003-2024-0001")
                    .accountHolderName("Charlie Brown")
                    .balance(new BigDecimal("1000.00"))
                    .currency("USD")
                    .accountType(AccountDto.AccountType.CHECKING)
                    .accountTypeId(2)
                    .status(AccountDto.AccountStatus.INACTIVE)
                    .userId(UUID.randomUUID())
                    .createdAt(LocalDateTime.now().minusMonths(2))
                    .updatedAt(LocalDateTime.now().minusWeeks(2))
                    .build(),
                Account.builder()
                    .id(UUID.randomUUID())
                    .accountNumber("ACC-004-2024-0001")
                    .accountHolderName("Diana Prince")
                    .balance(new BigDecimal("100000.00"))
                    .currency("USD")
                    .accountType(AccountDto.AccountType.CHECKING)
                    .accountTypeId(2)
                    .status(AccountDto.AccountStatus.ACTIVE)
                    .userId(UUID.randomUUID())
                    .createdAt(LocalDateTime.now().minusMonths(12))
                    .updatedAt(LocalDateTime.now().minusMonths(12))
                    .build(),
                Account.builder()
                    .id(UUID.randomUUID())
                    .accountNumber("ACC-005-2024-0001")
                    .accountHolderName("Edward Norton")
                    .balance(new BigDecimal("3500.75"))
                    .currency("USD")
                    .accountType(AccountDto.AccountType.SAVINGS)
                    .accountTypeId(1)
                    .status(AccountDto.AccountStatus.PENDING)
                    .userId(UUID.randomUUID())
                    .createdAt(LocalDateTime.now().minusDays(5))
                    .updatedAt(LocalDateTime.now().minusDays(5))
                    .build(),
                Account.builder()
                    .id(UUID.randomUUID())
                    .accountNumber("ACC-006-2024-0001")
                    .accountHolderName("Fiona Gallagher")
                    .balance(new BigDecimal("8500.00"))
                    .currency("GBP")
                    .accountType(AccountDto.AccountType.CHECKING)
                    .accountTypeId(2)
                    .status(AccountDto.AccountStatus.ACTIVE)
                    .userId(UUID.randomUUID())
                    .createdAt(LocalDateTime.now().minusMonths(1))
                    .updatedAt(LocalDateTime.now().minusMonths(1))
                    .build(),
                Account.builder()
                    .id(UUID.randomUUID())
                    .accountNumber("ACC-007-2024-0001")
                    .accountHolderName("George Martin")
                    .balance(new BigDecimal("42000.00"))
                    .currency("USD")
                    .accountType(AccountDto.AccountType.SAVINGS)
                    .accountTypeId(1)
                    .status(AccountDto.AccountStatus.ACTIVE)
                    .userId(UUID.randomUUID())
                    .createdAt(LocalDateTime.now().minusWeeks(3))
                    .updatedAt(LocalDateTime.now().minusWeeks(3))
                    .build(),
                Account.builder()
                    .id(UUID.randomUUID())
                    .accountNumber("ACC-008-2024-0001")
                    .accountHolderName("Hannah Montana")
                    .balance(new BigDecimal("200000.00"))
                    .currency("USD")
                    .accountType(AccountDto.AccountType.CHECKING)
                    .accountTypeId(2)
                    .status(AccountDto.AccountStatus.ACTIVE)
                    .userId(UUID.randomUUID())
                    .createdAt(LocalDateTime.now().minusMonths(8))
                    .updatedAt(LocalDateTime.now().minusMonths(8))
                    .build(),
                // Additional accounts for more test data
                Account.builder()
                    .id(UUID.randomUUID())
                    .accountNumber("ACC-001-2024-0003")
                    .accountHolderName("John Doe")
                    .balance(new BigDecimal("5000.00"))
                    .currency("EUR")
                    .accountType(AccountDto.AccountType.SAVINGS)
                    .accountTypeId(1)
                    .status(AccountDto.AccountStatus.ACTIVE)
                    .userId(UUID.randomUUID())
                    .createdAt(LocalDateTime.now().minusMonths(4))
                    .updatedAt(LocalDateTime.now().minusMonths(4))
                    .build(),
                Account.builder()
                    .id(UUID.randomUUID())
                    .accountNumber("ACC-002-2024-0003")
                    .accountHolderName("Bob Wilson")
                    .balance(new BigDecimal("1200.00"))
                    .currency("USD")
                    .accountType(AccountDto.AccountType.SAVINGS)
                    .accountTypeId(1)
                    .status(AccountDto.AccountStatus.ACTIVE)
                    .userId(UUID.randomUUID())
                    .createdAt(LocalDateTime.now().minusMonths(2))
                    .updatedAt(LocalDateTime.now().minusMonths(2))
                    .build()
            );
            
            accountRepository.saveAll(accounts);
            log.info("Successfully loaded {} accounts", accounts.size());
        } else {
            log.info("Accounts already exist in database, skipping data load");
        }
    }
}
