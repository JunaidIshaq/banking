package com.banking.exchange.controller;
import com.banking.exchange.service.ExchangeService;
import lombok.RequiredArgsConstructor; import org.springframework.http.ResponseEntity; import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal; import java.util.Map;
@RestController @RequestMapping("/api/exchange") @RequiredArgsConstructor
public class ExchangeController {
    private final ExchangeService exchangeService;
    @PostMapping public ResponseEntity<Map<String, BigDecimal>> exchange(@RequestBody Map<String, String> req) {
        BigDecimal result = exchangeService.exchange(req.get("from"), req.get("to"), new BigDecimal(req.get("amount")));
        return ResponseEntity.ok(Map.of("result", result));
    }
}
