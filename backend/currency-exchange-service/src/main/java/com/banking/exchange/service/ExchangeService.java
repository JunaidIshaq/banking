package com.banking.exchange.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class ExchangeService {
    private final Map<String, BigDecimal> rates = new HashMap<>();

    public ExchangeService() {
        rates.put("USD/EUR", new BigDecimal("0.85"));
        rates.put("EUR/USD", new BigDecimal("1.18"));
        rates.put("USD/GBP", new BigDecimal("0.73"));
        rates.put("GBP/USD", new BigDecimal("1.37"));
        rates.put("USD/JPY", new BigDecimal("110.0"));
    }

    public BigDecimal exchange(String from, String to, BigDecimal amount) {
        String key = from + "/" + to;
        BigDecimal rate = rates.getOrDefault(key, BigDecimal.ONE);
        return amount.multiply(rate);
    }
}
