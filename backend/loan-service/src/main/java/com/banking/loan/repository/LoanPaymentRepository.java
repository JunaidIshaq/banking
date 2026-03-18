package com.banking.loan.repository;

import com.banking.loan.entity.LoanPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LoanPaymentRepository extends JpaRepository<LoanPayment, UUID> {
    
    List<LoanPayment> findByLoanId(UUID loanId);
    
    Optional<LoanPayment> findByPaymentNumber(String paymentNumber);
    
    List<LoanPayment> findByLoanIdOrderByPaymentDateDesc(UUID loanId);
}
