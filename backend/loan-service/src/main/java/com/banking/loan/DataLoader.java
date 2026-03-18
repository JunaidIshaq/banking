package com.banking.loan;

import com.banking.loan.entity.Loan;
import com.banking.loan.entity.LoanStatus;
import com.banking.loan.entity.LoanType;
import com.banking.loan.repository.LoanRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataLoader implements CommandLineRunner {

    private final LoanRepository loanRepository;

    @Override
    public void run(String... args) {
        if (loanRepository.count() == 0) {
            log.info("Loading dummy data for loan-service...");
            List<Loan> loans = Arrays.asList(
                // Loans for John Doe (userId: 11111111)
                Loan.builder()
                    .loanNumber("LN-2024-001")
                    .userId(UUID.randomUUID())
                    .accountId(UUID.randomUUID())
                    .loanType(LoanType.PERSONAL)
                    .principalAmount(new BigDecimal("50000.00"))
                    .interestRate(new BigDecimal("12.50"))
                    .termMonths(36)
                    .monthlyPayment(new BigDecimal("1672.00"))
                    .totalAmount(new BigDecimal("60192.00"))
                    .paidAmount(new BigDecimal("16720.00"))
                    .remainingAmount(new BigDecimal("43472.00"))
                    .status(LoanStatus.ACTIVE)
                    .applicationDate(LocalDate.now().minusMonths(10))
                    .approvalDate(LocalDate.now().minusMonths(9))
                    .disbursementDate(LocalDate.now().minusMonths(9))
                    .startDate(LocalDate.now().minusMonths(9))
                    .endDate(LocalDate.now().plusMonths(27))
                    .purpose("Home Renovation")
                    .description("Loan for kitchen and bathroom renovation")
                    .build(),
                Loan.builder()
                    .loanNumber("LN-2024-002")
                    .userId(UUID.randomUUID())
                    .accountId(UUID.randomUUID())
                    .loanType(LoanType.AUTO)
                    .principalAmount(new BigDecimal("25000.00"))
                    .interestRate(new BigDecimal("8.50"))
                    .termMonths(60)
                    .monthlyPayment(new BigDecimal("507.50"))
                    .totalAmount(new BigDecimal("30450.00"))
                    .paidAmount(new BigDecimal("5075.00"))
                    .remainingAmount(new BigDecimal("25375.00"))
                    .status(LoanStatus.ACTIVE)
                    .applicationDate(LocalDate.now().minusMonths(11))
                    .approvalDate(LocalDate.now().minusMonths(10))
                    .disbursementDate(LocalDate.now().minusMonths(10))
                    .startDate(LocalDate.now().minusMonths(10))
                    .endDate(LocalDate.now().plusMonths(50))
                    .purpose("Car Purchase")
                    .description("Loan for new sedan")
                    .build(),
                    
                // Loans for Jane Smith (userId: 22222222)
                Loan.builder()
                    .loanNumber("LN-2024-003")
                    .userId(UUID.randomUUID())
                    .accountId(UUID.randomUUID())
                    .loanType(LoanType.MORTGAGE)
                    .principalAmount(new BigDecimal("300000.00"))
                    .interestRate(new BigDecimal("6.50"))
                    .termMonths(360)
                    .monthlyPayment(new BigDecimal("2400.00"))
                    .totalAmount(new BigDecimal("864000.00"))
                    .paidAmount(new BigDecimal("48000.00"))
                    .remainingAmount(new BigDecimal("252000.00"))
                    .status(LoanStatus.ACTIVE)
                    .applicationDate(LocalDate.now().minusMonths(24))
                    .approvalDate(LocalDate.now().minusMonths(23))
                    .disbursementDate(LocalDate.now().minusMonths(23))
                    .startDate(LocalDate.now().minusMonths(23))
                    .endDate(LocalDate.now().plusMonths(337))
                    .purpose("Home Purchase")
                    .description("Mortgage for new house")
                    .build(),
                    
                // Loans for Bob Wilson (userId: 33333333)
                Loan.builder()
                    .loanNumber("LN-2024-004")
                    .userId(UUID.randomUUID())
                    .accountId(UUID.randomUUID())
                    .loanType(LoanType.PERSONAL)
                    .principalAmount(new BigDecimal("10000.00"))
                    .interestRate(new BigDecimal("15.00"))
                    .termMonths(24)
                    .monthlyPayment(new BigDecimal("485.00"))
                    .totalAmount(new BigDecimal("11640.00"))
                    .paidAmount(new BigDecimal("5820.00"))
                    .remainingAmount(new BigDecimal("5820.00"))
                    .status(LoanStatus.ACTIVE)
                    .applicationDate(LocalDate.now().minusMonths(12))
                    .approvalDate(LocalDate.now().minusMonths(11))
                    .disbursementDate(LocalDate.now().minusMonths(11))
                    .startDate(LocalDate.now().minusMonths(11))
                    .endDate(LocalDate.now().plusMonths(13))
                    .purpose("Debt Consolidation")
                    .description("Personal loan for debt consolidation")
                    .build(),
                    
                // Loan for Alice Johnson (userId: 44444444)
                Loan.builder()
                    .loanNumber("LN-2024-005")
                    .userId(UUID.randomUUID())
                    .accountId(UUID.randomUUID())
                    .loanType(LoanType.BUSINESS)
                    .principalAmount(new BigDecimal("100000.00"))
                    .interestRate(new BigDecimal("10.00"))
                    .termMonths(48)
                    .monthlyPayment(new BigDecimal("2538.00"))
                    .totalAmount(new BigDecimal("121824.00"))
                    .paidAmount(new BigDecimal("76260.00"))
                    .remainingAmount(new BigDecimal("45564.00"))
                    .status(LoanStatus.ACTIVE)
                    .applicationDate(LocalDate.now().minusMonths(36))
                    .approvalDate(LocalDate.now().minusMonths(35))
                    .disbursementDate(LocalDate.now().minusMonths(35))
                    .startDate(LocalDate.now().minusMonths(35))
                    .endDate(LocalDate.now().plusMonths(13))
                    .purpose("Business Expansion")
                    .description("Loan for opening new branch")
                    .build(),
                    
                // Pending loan for Charlie Brown (userId: 55555555)
                Loan.builder()
                    .loanNumber("LN-2024-006")
                    .userId(UUID.randomUUID())
                    .accountId(UUID.randomUUID())
                    .loanType(LoanType.PERSONAL)
                    .principalAmount(new BigDecimal("8000.00"))
                    .interestRate(new BigDecimal("14.00"))
                    .termMonths(18)
                    .monthlyPayment(new BigDecimal("512.00"))
                    .totalAmount(new BigDecimal("9216.00"))
                    .paidAmount(BigDecimal.ZERO)
                    .remainingAmount(new BigDecimal("9216.00"))
                    .status(LoanStatus.PENDING)
                    .applicationDate(LocalDate.now().minusDays(5))
                    .build(),
                    
                // Rejected loan
                Loan.builder()
                    .loanNumber("LN-2024-007")
                    .userId(UUID.randomUUID())
                    .accountId(UUID.randomUUID())
                    .loanType(LoanType.PERSONAL)
                    .principalAmount(new BigDecimal("200000.00"))
                    .interestRate(new BigDecimal("18.00"))
                    .termMonths(48)
                    .monthlyPayment(new BigDecimal("5950.00"))
                    .totalAmount(new BigDecimal("285600.00"))
                    .paidAmount(BigDecimal.ZERO)
                    .remainingAmount(new BigDecimal("200000.00"))
                    .status(LoanStatus.REJECTED)
                    .applicationDate(LocalDate.now().minusMonths(2))
                    .purpose("Investment")
                    .description("Investment loan - rejected due to insufficient credit history")
                    .build(),
                    
                // Paid off loan
                Loan.builder()
                    .loanNumber("LN-2023-008")
                    .userId(UUID.randomUUID())
                    .accountId(UUID.randomUUID())
                    .loanType(LoanType.PERSONAL)
                    .principalAmount(new BigDecimal("5000.00"))
                    .interestRate(new BigDecimal("12.00"))
                    .termMonths(12)
                    .monthlyPayment(new BigDecimal("444.00"))
                    .totalAmount(new BigDecimal("5328.00"))
                    .paidAmount(new BigDecimal("5328.00"))
                    .remainingAmount(BigDecimal.ZERO)
                    .status(LoanStatus.PAID_OFF)
                    .applicationDate(LocalDate.now().minusMonths(15))
                    .approvalDate(LocalDate.now().minusMonths(14))
                    .disbursementDate(LocalDate.now().minusMonths(14))
                    .startDate(LocalDate.now().minusMonths(14))
                    .endDate(LocalDate.now().minusMonths(2))
                    .purpose("Emergency Expenses")
                    .description("Emergency personal loan - fully paid")
                    .build(),
                    
                // Loan with missed payments
                Loan.builder()
                    .loanNumber("LN-2024-009")
                    .userId(UUID.randomUUID())
                    .accountId(UUID.randomUUID())
                    .loanType(LoanType.PERSONAL)
                    .principalAmount(new BigDecimal("15000.00"))
                    .interestRate(new BigDecimal("16.00"))
                    .termMonths(30)
                    .monthlyPayment(new BigDecimal("595.00"))
                    .totalAmount(new BigDecimal("17850.00"))
                    .paidAmount(new BigDecimal("3570.00"))
                    .remainingAmount(new BigDecimal("14280.00"))
                    .status(LoanStatus.APPROVED)
                    .applicationDate(LocalDate.now().minusMonths(8))
                    .approvalDate(LocalDate.now().minusMonths(7))
                    .disbursementDate(LocalDate.now().minusMonths(7))
                    .startDate(LocalDate.now().minusMonths(7))
                    .endDate(LocalDate.now().plusMonths(23))
                    .purpose("Medical Expenses")
                    .description("Medical loan - defaulted")
                    .build(),
                    
                // Another active loan
                Loan.builder()
                    .loanNumber("LN-2024-010")
                    .userId(UUID.randomUUID())
                    .accountId(UUID.randomUUID())
                    .loanType(LoanType.EDUCATION)
                    .principalAmount(new BigDecimal("35000.00"))
                    .interestRate(new BigDecimal("7.00"))
                    .termMonths(60)
                    .monthlyPayment(new BigDecimal("690.00"))
                    .totalAmount(new BigDecimal("41400.00"))
                    .paidAmount(new BigDecimal("13800.00"))
                    .remainingAmount(new BigDecimal("27600.00"))
                    .status(LoanStatus.ACTIVE)
                    .applicationDate(LocalDate.now().minusMonths(22))
                    .approvalDate(LocalDate.now().minusMonths(21))
                    .disbursementDate(LocalDate.now().minusMonths(21))
                    .startDate(LocalDate.now().minusMonths(21))
                    .endDate(LocalDate.now().plusMonths(39))
                    .purpose("Higher Education")
                    .description("Education loan for graduate studies")
                    .build()
            );
            
            loanRepository.saveAll(loans);
            log.info("Successfully loaded {} loans", loans.size());
        } else {
            log.info("Loans already exist in database, skipping data load");
        }
    }
}
