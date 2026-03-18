package com.banking.statements.dto;

import com.banking.statements.entity.AccountStatement;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Request DTO for generating account statements.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatementRequest {

    @NotNull(message = "Account ID is required")
    private UUID accountId;

    @NotBlank(message = "Account number is required")
    private String accountNumber;

    @NotNull(message = "Start date is required")
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    private LocalDate endDate;

    private AccountStatement.StatementType statementType;

    private String accountHolderName;
}
