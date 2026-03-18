package com.banking.loan.dto;

import com.banking.loan.entity.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoanPaymentResponse {
    private UUID id;
    private String paymentNumber;
    private UUID loanId;
    private BigDecimal paymentAmount;
    private BigDecimal principalAmount;
    private BigDecimal interestAmount;
    private LocalDate paymentDate;
    private PaymentStatus status;
    private BigDecimal remainingBalance;
    private String paymentMethod;
    private String transactionId;
    private String notes;
    private LocalDateTime createdAt;
}
