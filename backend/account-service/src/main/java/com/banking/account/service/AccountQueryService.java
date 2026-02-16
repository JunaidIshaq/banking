package com.banking.account.service;

import com.banking.common.dto.AccountDto;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class AccountQueryService {

    public List<AccountDto> listAccounts() {
        return List.of(
                new AccountDto("ACC-1001", "Ayesha Khan", new BigDecimal("15800.45"), "USD"),
                new AccountDto("ACC-1002", "Rohan Patel", new BigDecimal("9200.00"), "USD")
        );
    }
}
