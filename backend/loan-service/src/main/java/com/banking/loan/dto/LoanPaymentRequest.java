package com.banking.loan.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoanPaymentRequest {
    
    @NotNull(message = "Loan ID is required")
    private UUID loanId;
    
    @NotNull(message = "Payment amount is required")
    @DecimalMin(value = "0.01", message = "Minimum payment is 0.01")
    private BigDecimal paymentAmount;
    
    private String paymentMethod;

    private String notes;

}
