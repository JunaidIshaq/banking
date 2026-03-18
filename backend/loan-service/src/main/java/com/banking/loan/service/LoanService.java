package com.banking.loan.service;

import com.banking.loan.dto.*;
import com.banking.loan.entity.*;
import com.banking.loan.repository.LoanPaymentRepository;
import com.banking.loan.repository.LoanRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class LoanService {
    
    private final LoanRepository loanRepository;
    private final LoanPaymentRepository loanPaymentRepository;
    
    // Interest rates by loan type
    private static final BigDecimal PERSONAL_RATE = new BigDecimal("12.0");
    private static final BigDecimal HOME_RATE = new BigDecimal("8.5");
    private static final BigDecimal AUTO_RATE = new BigDecimal("9.5");
    private static final BigDecimal BUSINESS_RATE = new BigDecimal("14.0");
    private static final BigDecimal EDUCATION_RATE = new BigDecimal("7.0");
    private static final BigDecimal GOLD_RATE = new BigDecimal("11.0");
    private static final BigDecimal DEFAULT_RATE = new BigDecimal("10.0");
    
    @Transactional
    public LoanResponse applyForLoan(LoanApplicationRequest request, UUID userId) {
        log.info("Processing loan application for user: {}, amount: {}", userId, request.getPrincipalAmount());
        
        // Generate loan number
        String loanNumber = "LN" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        
        // Get interest rate based on loan type
        BigDecimal interestRate = getInterestRate(request.getLoanType());
        
        // Calculate monthly payment using amortization formula
        BigDecimal monthlyPayment = calculateMonthlyPayment(
            request.getPrincipalAmount(),
            interestRate,
            request.getTermMonths()
        );
        
        // Calculate total amount
        BigDecimal totalAmount = monthlyPayment.multiply(new BigDecimal(request.getTermMonths()));
        
        // Calculate end date
        LocalDate endDate = LocalDate.now().plusMonths(request.getTermMonths());
        
        Loan loan = Loan.builder()
            .loanNumber(loanNumber)
            .userId(userId)
            .accountId(request.getAccountId())
            .loanType(request.getLoanType())
            .principalAmount(request.getPrincipalAmount())
            .interestRate(interestRate)
            .termMonths(request.getTermMonths())
            .monthlyPayment(monthlyPayment)
            .totalAmount(totalAmount)
            .paidAmount(BigDecimal.ZERO)
            .remainingAmount(totalAmount)
            .status(LoanStatus.PENDING)
            .purpose(request.getPurpose())
            .description(request.getDescription())
            .endDate(endDate)
            .build();
        
        loan = loanRepository.save(loan);
        log.info("Loan application submitted successfully: {}", loanNumber);
        
        return mapToResponse(loan);
    }
    
    @Transactional
    public LoanResponse approveLoan(UUID loanId, Long approvedBy) {
        log.info("Approving loan: {}", loanId);
        
        Loan loan = loanRepository.findById(loanId)
            .orElseThrow(() -> new RuntimeException("Loan not found: " + loanId));
        
        if (loan.getStatus() != LoanStatus.PENDING) {
            throw new RuntimeException("Only pending loans can be approved");
        }
        
        loan.setStatus(LoanStatus.APPROVED);
        loan.setApprovalDate(LocalDate.now());
        loan.setDisbursementDate(LocalDate.now());
        loan.setStartDate(LocalDate.now());
        
        loan = loanRepository.save(loan);
        log.info("Loan approved: {}", loan.getLoanNumber());
        
        return mapToResponse(loan);
    }
    
    @Transactional
    public LoanResponse disburseLoan(UUID loanId) {
        log.info("Disbursing loan: {}", loanId);
        
        Loan loan = loanRepository.findById(loanId)
            .orElseThrow(() -> new RuntimeException("Loan not found: " + loanId));
        
        if (loan.getStatus() != LoanStatus.APPROVED) {
            throw new RuntimeException("Only approved loans can be disbursed");
        }
        
        loan.setStatus(LoanStatus.DISBURSED);
        loan = loanRepository.save(loan);
        
        // After disbursement, mark as active
        loan.setStatus(LoanStatus.ACTIVE);
        loan = loanRepository.save(loan);
        
        log.info("Loan disbursed: {}", loan.getLoanNumber());
        return mapToResponse(loan);
    }
    
    @Transactional
    public LoanPaymentResponse makePayment(LoanPaymentRequest request, UUID userId) {
        log.info("Processing payment for loan: {}, amount: {}", request.getLoanId(), request.getPaymentAmount());
        
        Loan loan = loanRepository.findById(request.getLoanId())
            .orElseThrow(() -> new RuntimeException("Loan not found: " + request.getLoanId()));
        
        if (loan.getUserId() != userId) {
            throw new RuntimeException("Unauthorized: This loan does not belong to the user");
        }
        
        if (loan.getStatus() != LoanStatus.ACTIVE && loan.getStatus() != LoanStatus.DISBURSED) {
            throw new RuntimeException("Loan is not active for payments");
        }
        
        // Calculate principal and interest split
        BigDecimal interestAmount = loan.getRemainingAmount()
            .multiply(loan.getInterestRate())
            .divide(new BigDecimal("1200"), 4, RoundingMode.HALF_UP);
        
        BigDecimal principalAmount = request.getPaymentAmount().subtract(interestAmount);
        if (principalAmount.compareTo(BigDecimal.ZERO) < 0) {
            principalAmount = BigDecimal.ZERO;
        }
        
        // Update loan
        BigDecimal newPaidAmount = loan.getPaidAmount().add(request.getPaymentAmount());
        BigDecimal newRemainingAmount = loan.getRemainingAmount().subtract(principalAmount);
        
        loan.setPaidAmount(newPaidAmount);
        loan.setRemainingAmount(newRemainingAmount);
        
        if (newRemainingAmount.compareTo(BigDecimal.ZERO) <= 0) {
            loan.setStatus(LoanStatus.PAID_OFF);
            loan.setRemainingAmount(BigDecimal.ZERO);
        }
        
        loanRepository.save(loan);
        
        // Create payment record
        String paymentNumber = "PMT" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        
        LoanPayment payment = LoanPayment.builder()
            .paymentNumber(paymentNumber)
            .loanId(loan.getId())
            .paymentAmount(request.getPaymentAmount())
            .principalAmount(principalAmount)
            .interestAmount(interestAmount)
            .paymentDate(LocalDate.now())
            .status(PaymentStatus.COMPLETED)
            .remainingBalance(newRemainingAmount)
            .paymentMethod(request.getPaymentMethod())
            .notes(request.getNotes())
            .build();
        
        payment = loanPaymentRepository.save(payment);
        
        log.info("Payment processed successfully: {}", paymentNumber);
        
        return mapPaymentToResponse(payment);
    }
    
    public LoanResponse getLoanById(UUID loanId, UUID userId) {
        Loan loan = loanRepository.findById(loanId)
            .orElseThrow(() -> new RuntimeException("Loan not found: " + loanId));
        
        if (loan.getUserId() != userId) {
            throw new RuntimeException("Unauthorized");
        }
        
        return mapToResponse(loan);
    }
    
    public List<LoanResponse> getUserLoans(UUID userId) {
        return loanRepository.findByUserId(userId).stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }
    
    public List<LoanResponse> getUserActiveLoans(UUID userId) {
        List<LoanStatus> activeStatuses = List.of(LoanStatus.ACTIVE, LoanStatus.DISBURSED);
        return loanRepository.findByUserIdAndStatusIn(userId, activeStatuses).stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());
    }
    
    public List<LoanPaymentResponse> getLoanPayments(UUID loanId, UUID userId) {
        Loan loan = loanRepository.findById(loanId)
            .orElseThrow(() -> new RuntimeException("Loan not found: " + loanId));
        
        if (loan.getUserId() != userId) {
            throw new RuntimeException("Unauthorized");
        }
        
        return loanPaymentRepository.findByLoanIdOrderByPaymentDateDesc(loanId).stream()
            .map(this::mapPaymentToResponse)
            .collect(Collectors.toList());
    }
    
    private BigDecimal getInterestRate(LoanType loanType) {
        return switch (loanType) {
            case PERSONAL -> PERSONAL_RATE;
            case HOME -> HOME_RATE;
            case AUTO -> AUTO_RATE;
            case BUSINESS -> BUSINESS_RATE;
            case EDUCATION -> EDUCATION_RATE;
            case GOLD -> GOLD_RATE;
            default -> DEFAULT_RATE;
        };
    }
    
    private BigDecimal calculateMonthlyPayment(BigDecimal principal, BigDecimal annualRate, int termMonths) {
        // EMI = P * r * (1 + r)^n / ((1 + r)^n - 1)
        BigDecimal monthlyRate = annualRate.divide(new BigDecimal("1200"), 8, RoundingMode.HALF_UP);
        BigDecimal onePlusR = BigDecimal.ONE.add(monthlyRate);
        BigDecimal onePlusRPowN = onePlusR.pow(termMonths);
        
        BigDecimal numerator = principal.multiply(monthlyRate).multiply(onePlusRPowN);
        BigDecimal denominator = onePlusRPowN.subtract(BigDecimal.ONE);
        
        return numerator.divide(denominator, 4, RoundingMode.HALF_UP);
    }
    
    private LoanResponse mapToResponse(Loan loan) {
        return LoanResponse.builder()
            .id(loan.getId())
            .loanNumber(loan.getLoanNumber())
            .userId(loan.getUserId())
            .accountId(loan.getAccountId())
            .loanType(loan.getLoanType())
            .principalAmount(loan.getPrincipalAmount())
            .interestRate(loan.getInterestRate())
            .termMonths(loan.getTermMonths())
            .monthlyPayment(loan.getMonthlyPayment())
            .totalAmount(loan.getTotalAmount())
            .paidAmount(loan.getPaidAmount())
            .remainingAmount(loan.getRemainingAmount())
            .status(loan.getStatus())
            .applicationDate(loan.getApplicationDate())
            .approvalDate(loan.getApprovalDate())
            .disbursementDate(loan.getDisbursementDate())
            .startDate(loan.getStartDate())
            .endDate(loan.getEndDate())
            .purpose(loan.getPurpose())
            .description(loan.getDescription())
            .createdAt(loan.getCreatedAt())
            .updatedAt(loan.getUpdatedAt())
            .build();
    }
    
    private LoanPaymentResponse mapPaymentToResponse(LoanPayment payment) {
        return LoanPaymentResponse.builder()
            .id(payment.getId())
            .paymentNumber(payment.getPaymentNumber())
            .loanId(payment.getLoanId())
            .paymentAmount(payment.getPaymentAmount())
            .principalAmount(payment.getPrincipalAmount())
            .interestAmount(payment.getInterestAmount())
            .paymentDate(payment.getPaymentDate())
            .status(payment.getStatus())
            .remainingBalance(payment.getRemainingBalance())
            .paymentMethod(payment.getPaymentMethod())
            .transactionId(payment.getTransactionId())
            .notes(payment.getNotes())
            .createdAt(payment.getCreatedAt())
            .build();
    }
}
