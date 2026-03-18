package com.banking.loan.repository;

import com.banking.loan.entity.Loan;
import com.banking.loan.entity.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LoanRepository extends JpaRepository<Loan, UUID> {
    
    Optional<Loan> findByLoanNumber(String loanNumber);
    
    List<Loan> findByUserId(UUID userId);
    
    List<Loan> findByAccountId(UUID accountId);
    
    List<Loan> findByUserIdAndStatus(UUID userId, LoanStatus status);
    
    @Query("SELECT l FROM Loan l WHERE l.userId = :userId AND l.status IN :statuses")
    List<Loan> findByUserIdAndStatusIn(@Param("userId") UUID userId, @Param("statuses") List<LoanStatus> statuses);
    
    @Query("SELECT l FROM Loan l WHERE l.status = 'ACTIVE' OR l.status = 'DISBURSED'")
    List<Loan> findAllActiveLoans();
    
    @Query("SELECT COUNT(l) FROM Loan l WHERE l.userId = :userId AND l.status = :status")
    Long countByUserIdAndStatus(@Param("userId") UUID userId, @Param("status") LoanStatus status);
}
