package com.banking.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountDto {
    private UUID id;
    private String accountNumber;
    private String accountHolderName;
    private BigDecimal balance;
    private String currency;
    private AccountType accountType;
    private AccountStatus status;
    private UUID userId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public enum AccountType {
        SAVINGS, CHECKING, FIXED_DEPOSIT, CURRENT
    }
    
    public enum AccountStatus {
        PENDING, ACTIVE, INACTIVE, BLOCKED, CLOSED
    }
}
