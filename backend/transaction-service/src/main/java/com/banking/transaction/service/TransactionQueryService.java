package com.banking.transaction.service;

import com.banking.common.dto.TransactionDto;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class TransactionQueryService {

    public List<TransactionDto> listTransactions() {
        return List.of(
                TransactionDto.builder()
                        .id(UUID.randomUUID())
                        .transactionId("TRX-7001")
                        .accountNumber("ACC-1001")
                        .type(TransactionDto.TransactionType.WITHDRAWAL)
                        .amount(new BigDecimal("-120.00"))
                        .description("Withdrawal")
                        .status(TransactionDto.TransactionStatus.COMPLETED)
                        .createdAt(LocalDateTime.now().minusSeconds(3600))
                        .build(),
                TransactionDto.builder()
                        .id(UUID.randomUUID())
                        .transactionId("TRX-7002")
                        .accountNumber("ACC-1001")
                        .type(TransactionDto.TransactionType.DEPOSIT)
                        .amount(new BigDecimal("450.00"))
                        .description("Deposit")
                        .status(TransactionDto.TransactionStatus.COMPLETED)
                        .createdAt(LocalDateTime.now().minusSeconds(7200))
                        .build()
        );
    }
}
