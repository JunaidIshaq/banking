package com.banking.transaction.service;

import com.banking.common.dto.TransactionDto;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
public class TransactionQueryService {

    public List<TransactionDto> listTransactions() {
        return List.of(
                new TransactionDto("TRX-7001", "ACC-1001", new BigDecimal("-120.00"), "DEBIT", Instant.now().minusSeconds(3600)),
                new TransactionDto("TRX-7002", "ACC-1001", new BigDecimal("450.00"), "CREDIT", Instant.now().minusSeconds(7200))
        );
    }
}
