package com.banking.common.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record TransactionDto(String id, String accountId, BigDecimal amount, String type, Instant timestamp) {
}
