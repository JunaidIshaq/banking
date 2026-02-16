package com.banking.transaction.controller;

import com.banking.common.dto.TransactionDto;
import com.banking.transaction.service.TransactionQueryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionQueryService transactionQueryService;

    public TransactionController(TransactionQueryService transactionQueryService) {
        this.transactionQueryService = transactionQueryService;
    }

    @GetMapping
    public List<TransactionDto> getTransactions() {
        return transactionQueryService.listTransactions();
    }
}
