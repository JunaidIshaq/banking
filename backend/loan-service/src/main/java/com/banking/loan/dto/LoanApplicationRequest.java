package com.banking.loan.dto;

import com.banking.loan.entity.LoanType;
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
public class LoanApplicationRequest {
    
    @NotNull(message = "Account ID is required")
    private UUID accountId;
    
    @NotNull(message = "Loan type is required")
    private LoanType loanType;
    
    @NotNull(message = "Principal amount is required")
    @DecimalMin(value = "100.0", message = "Minimum loan amount is 100")
    @DecimalMax(value = "10000000.0", message = "Maximum loan amount is 10,000,000")
    private BigDecimal principalAmount;
    
    @NotNull(message = "Term is required")
    @Min(value = 1, message = "Minimum term is 1 month")
    @Max(value = 360, message = "Maximum term is 360 months")
    private Integer termMonths;
    
    private String purpose;
    
    private String description;
}
