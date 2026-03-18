package com.banking.statements.dto;

import com.banking.statements.entity.AccountStatement;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Response DTO for account statements.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatementResponse {

    private UUID id;

    private String statementNumber;

    private UUID accountId;

    private String accountNumber;

    private String accountHolderName;

    private UUID userId;

    private String statementType;

    private LocalDate startDate;

    private LocalDate endDate;

    private BigDecimal openingBalance;

    private BigDecimal closingBalance;

    private BigDecimal totalCredits;

    private BigDecimal totalDebits;

    private LocalDateTime generatedAt;

    private List<TransactionResponse> transactions;

    /**
     * Transaction response DTO.
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TransactionResponse {
        private UUID id;
        private String transactionId;
        private LocalDateTime transactionDate;
        private String transactionType;
        private BigDecimal amount;
        private BigDecimal balanceAfterTransaction;
        private String description;
        private String referenceNumber;
        private String counterpartyAccount;
        private String counterpartyName;
    }

    /**
     * Convert entity to response DTO.
     */
    public static StatementResponse fromEntity(AccountStatement entity) {
        return StatementResponse.builder()
                .id(entity.getId())
                .statementNumber(entity.getStatementNumber())
                .accountId(entity.getAccountId())
                .accountNumber(entity.getAccountNumber())
                .accountHolderName(entity.getAccountHolderName())
                .userId(entity.getUserId())
                .statementType(entity.getStatementType().name())
                .startDate(entity.getStartDate())
                .endDate(entity.getEndDate())
                .openingBalance(entity.getOpeningBalance())
                .closingBalance(entity.getClosingBalance())
                .totalCredits(entity.getTotalCredits())
                .totalDebits(entity.getTotalDebits())
                .generatedAt(entity.getGeneratedAt())
                .transactions(entity.getTransactions().stream()
                        .map(StatementResponse::fromEntity)
                        .toList())
                .build();
    }

    /**
     * Convert transaction entity to response DTO.
     */
    public static TransactionResponse fromEntity(
            com.banking.statements.entity.StatementTransaction entity) {
        return TransactionResponse.builder()
                .id(entity.getId())
                .transactionId(entity.getTransactionId())
                .transactionDate(entity.getTransactionDate())
                .transactionType(entity.getTransactionType().name())
                .amount(entity.getAmount())
                .balanceAfterTransaction(entity.getBalanceAfterTransaction())
                .description(entity.getDescription())
                .referenceNumber(entity.getReferenceNumber())
                .counterpartyAccount(entity.getCounterpartyAccount())
                .counterpartyName(entity.getCounterpartyName())
                .build();
    }
}
