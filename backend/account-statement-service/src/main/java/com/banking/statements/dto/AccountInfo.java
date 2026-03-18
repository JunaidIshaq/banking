package com.banking.statements.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * DTO for account information from account service.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountInfo {

    private UUID id;

    private String accountNumber;

    private String accountHolderName;

    private BigDecimal balance;

    private String currency;

    private String accountType;

    private String status;

    private UUID userId;

}
