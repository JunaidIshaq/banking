package com.banking.statements.controller;

import com.banking.statements.dto.StatementRequest;
import com.banking.statements.dto.StatementResponse;
import com.banking.statements.service.StatementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * REST Controller for account statement operations.
 */
@RestController
@RequestMapping("/api/statements")
@RequiredArgsConstructor
@Tag(name = "Account Statements", description = "APIs for generating and retrieving account statements")
public class StatementController {

    private final StatementService statementService;

    /**
     * Generate a new account statement.
     */
    @PostMapping
    @Operation(summary = "Generate Account Statement", 
               description = "Generate a new account statement for a specific date range")
    public ResponseEntity<StatementResponse> generateStatement(
            @Valid @RequestBody StatementRequest request,
            @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        
        StatementResponse response = statementService.generateStatement(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Get statement by ID.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get Statement by ID", 
               description = "Retrieve an account statement by its ID")
    public ResponseEntity<StatementResponse> getStatementById(
            @Parameter(description = "Statement ID") @PathVariable("id") UUID id) {
        
        return statementService.getStatementById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Get all statements for an account.
     */
    @GetMapping("/account/{accountId}")
    @Operation(summary = "Get Statements by Account", 
               description = "Retrieve all account statements for a specific account")
    public ResponseEntity<List<StatementResponse>> getStatementsByAccountId(
            @Parameter(description = "Account ID") @PathVariable("accountId") UUID accountId) {
        
        List<StatementResponse> statements = statementService.getStatementsByAccountId(accountId);
        return ResponseEntity.ok(statements);
    }

    /**
     * Get statements for an account within a date range.
     */
    @GetMapping("/account/{accountId}/date-range")
    @Operation(summary = "Get Statements by Date Range", 
               description = "Retrieve account statements for a specific account within a date range")
    public ResponseEntity<List<StatementResponse>> getStatementsByDateRange(
            @Parameter(description = "Account ID") @PathVariable("accountId") UUID accountId,
            @Parameter(description = "Start date (yyyy-MM-dd)") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "End date (yyyy-MM-dd)") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        List<StatementResponse> statements = statementService.getStatementsByDateRange(
                accountId, startDate, endDate);
        return ResponseEntity.ok(statements);
    }

    /**
     * Generate statement with query parameters (alternative endpoint).
     */
    @PostMapping("/generate")
    @Operation(summary = "Generate Statement with Parameters", 
               description = "Generate an account statement using query parameters")
    public ResponseEntity<StatementResponse> generateStatementWithParams(
            @Parameter(description = "Account ID") @RequestParam UUID accountId,
            @Parameter(description = "Account Number") @RequestParam String accountNumber,
            @Parameter(description = "Start date (yyyy-MM-dd)") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "End date (yyyy-MM-dd)") 
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @Parameter(description = "Statement Type") 
            @RequestParam(required = false) String statementType) {
        
        StatementRequest request = StatementRequest.builder()
                .accountId(accountId)
                .accountNumber(accountNumber)
                .startDate(startDate)
                .endDate(endDate)
                .build();
        
        StatementResponse response = statementService.generateStatement(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
