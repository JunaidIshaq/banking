package com.banking.transaction.repository;

import com.banking.transaction.entity.Transaction;
import com.banking.common.dto.TransactionDto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, UUID> {

    List<Transaction> findByAccountNumber(String accountNumber);

    List<Transaction> findByStatus(TransactionDto.TransactionStatus status);

}
