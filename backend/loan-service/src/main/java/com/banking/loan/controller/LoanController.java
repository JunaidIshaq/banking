package com.banking.loan.controller;

import com.banking.loan.dto.*;
import com.banking.loan.service.LoanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/loans")
@RequiredArgsConstructor
public class LoanController {
    
    private final LoanService loanService;
    
    @PostMapping("/apply")
    public ResponseEntity<LoanResponse> applyForLoan(
            @Valid @RequestBody LoanApplicationRequest request,
            @RequestHeader("X-User-Id") UUID userId) {
        LoanResponse response = loanService.applyForLoan(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @PostMapping("/{loanId}/approve")
    public ResponseEntity<LoanResponse> approveLoan(
            @PathVariable("loanId") UUID loanId,
            @RequestHeader("X-User-Id") Long approvedBy) {
        LoanResponse response = loanService.approveLoan(loanId, approvedBy);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/{loanId}/disburse")
    public ResponseEntity<LoanResponse> disburseLoan(@PathVariable("loanId") UUID loanId) {
        LoanResponse response = loanService.disburseLoan(loanId);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/payments")
    public ResponseEntity<LoanPaymentResponse> makePayment(
            @Valid @RequestBody LoanPaymentRequest request,
            @RequestHeader("X-User-Id") UUID userId) {
        LoanPaymentResponse response = loanService.makePayment(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping("/{loanId}")
    public ResponseEntity<LoanResponse> getLoan(
            @PathVariable("loanId") UUID loanId,
            @RequestHeader("X-User-Id") UUID userId) {
        LoanResponse response = loanService.getLoanById(loanId, userId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping
    public ResponseEntity<List<LoanResponse>> getUserLoans(
            @RequestHeader("X-User-Id") UUID userId) {
        List<LoanResponse> loans = loanService.getUserLoans(userId);
        return ResponseEntity.ok(loans);
    }
    
    @GetMapping("/active")
    public ResponseEntity<List<LoanResponse>> getActiveLoans(
            @RequestHeader("X-User-Id") UUID userId) {
        List<LoanResponse> loans = loanService.getUserActiveLoans(userId);
        return ResponseEntity.ok(loans);
    }
    
    @GetMapping("/{loanId}/payments")
    public ResponseEntity<List<LoanPaymentResponse>> getLoanPayments(
            @PathVariable("loanId") UUID loanId,
            @RequestHeader("X-User-Id") UUID userId) {
        List<LoanPaymentResponse> payments = loanService.getLoanPayments(loanId, userId);
        return ResponseEntity.ok(payments);
    }
}
