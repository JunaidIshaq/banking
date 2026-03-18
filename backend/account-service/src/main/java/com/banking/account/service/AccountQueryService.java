package com.banking.account.service;

import com.banking.common.dto.AccountDto;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class AccountQueryService {

    public List<AccountDto> listAccounts() {
        return List.of(
                AccountDto.builder()
                        .accountNumber("ACC-1001")
                        .accountHolderName("Ayesha Khan")
                        .balance(new BigDecimal("15800.45"))
                        .currency("USD")
                        .build(),
                AccountDto.builder()
                        .accountNumber("ACC-1002")
                        .accountHolderName("Rohan Patel")
                        .balance(new BigDecimal("9200.00"))
                        .currency("USD")
                        .build()
        );
    }
}
