package com.banking.common.dto;

import java.math.BigDecimal;

public record AccountDto(String id, String ownerName, BigDecimal balance, String currency) {
}
