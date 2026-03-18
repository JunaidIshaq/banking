package com.banking.statements.service;

import com.banking.statements.dto.StatementRequest;
import com.banking.statements.dto.StatementResponse;
import com.banking.statements.entity.AccountStatement;
import com.banking.statements.repository.AccountStatementRepository;
import com.banking.statements.repository.StatementTransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for StatementService.
 */
@ExtendWith(MockitoExtension.class)
class StatementServiceTest {

    @Mock
    private AccountStatementRepository accountStatementRepository;

    @Mock
    private StatementTransactionRepository statementTransactionRepository;

    @InjectMocks
    private StatementService statementService;

    private StatementRequest validRequest;
    private AccountStatement existingStatement;

    @BeforeEach
    void setUp() {
        // Create a valid statement request
        validRequest = StatementRequest.builder()
                .accountId(UUID.randomUUID())
                .accountNumber("ACC-12345")
                .accountHolderName("John Doe")
                .startDate(LocalDate.of(2024, 1, 1))
                .endDate(LocalDate.of(2024, 1, 31))
                .statementType(AccountStatement.StatementType.MONTHLY)
                .build();

        // Create an existing statement
        existingStatement = AccountStatement.builder()
                .id(UUID.randomUUID())
                .statementNumber("STMT-20240101-12345678")
                .accountId(UUID.randomUUID())
                .accountNumber("ACC-12345")
                .accountHolderName("John Doe")
                .userId(UUID.randomUUID())
                .statementType(AccountStatement.StatementType.MONTHLY)
                .startDate(LocalDate.of(2024, 1, 1))
                .endDate(LocalDate.of(2024, 1, 31))
                .openingBalance(BigDecimal.valueOf(1000))
                .closingBalance(BigDecimal.valueOf(1500))
                .totalCredits(BigDecimal.valueOf(500))
                .totalDebits(BigDecimal.ZERO)
                .generatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void generateStatement_Success() {
        // Arrange
        when(accountStatementRepository.findByAccountIdAndStartDateGreaterThanEqualAndEndDateLessThanEqual(
                any(), any(), any())).thenReturn(List.of());
        when(accountStatementRepository.findLatestStatementBeforeDate(any(), any())).thenReturn(Optional.empty());
        when(accountStatementRepository.save(any(AccountStatement.class))).thenAnswer(invocation -> {
            AccountStatement statement = invocation.getArgument(0);
            statement.setId(UUID.randomUUID());
            return statement;
        });

        // Act
        StatementResponse response = statementService.generateStatement(validRequest);

        // Assert
        assertNotNull(response);
        assertEquals(UUID.randomUUID(), response.getAccountId());
        assertEquals("ACC-12345", response.getAccountNumber());
        assertEquals("John Doe", response.getAccountHolderName());
        assertEquals(LocalDate.of(2024, 1, 1), response.getStartDate());
        assertEquals(LocalDate.of(2024, 1, 31), response.getEndDate());
        assertEquals(BigDecimal.ZERO, response.getOpeningBalance());
        assertEquals(BigDecimal.ZERO, response.getClosingBalance());
        assertEquals("MONTHLY", response.getStatementType());
        
        verify(accountStatementRepository).save(any(AccountStatement.class));
    }

    @Test
    void generateStatement_ExistingStatement_ReturnsExisting() {
        // Arrange
        when(accountStatementRepository.findByAccountIdAndStartDateGreaterThanEqualAndEndDateLessThanEqual(
                any(), any(), any())).thenReturn(List.of(existingStatement));

        // Act
        StatementResponse response = statementService.generateStatement(validRequest);

        // Assert
        assertNotNull(response);
        assertEquals("STMT-20240101-12345678", response.getStatementNumber());
        
        verify(accountStatementRepository, never()).save(any());
    }

    @Test
    void generateStatement_InvalidDateRange_ThrowsException() {
        // Arrange - start date after end date
        StatementRequest invalidRequest = StatementRequest.builder()
                .accountId(UUID.randomUUID())
                .accountNumber("ACC-12345")
                .startDate(LocalDate.of(2024, 1, 31))
                .endDate(LocalDate.of(2024, 1, 1))
                .build();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> 
                statementService.generateStatement(invalidRequest));
    }

    @Test
    void generateStatement_FutureStartDate_ThrowsException() {
        // Arrange - start date in the future
        StatementRequest invalidRequest = StatementRequest.builder()
                .accountId(UUID.randomUUID())
                .accountNumber("ACC-12345")
                .startDate(LocalDate.now().plusDays(1))
                .endDate(LocalDate.now().plusDays(30))
                .build();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> 
                statementService.generateStatement(invalidRequest));
    }

    @Test
    void getStatementById_Found() {
        // Arrange
        when(accountStatementRepository.findById(UUID.randomUUID())).thenReturn(Optional.of(existingStatement));

        // Act
        Optional<StatementResponse> response = statementService.getStatementById(UUID.randomUUID());

        // Assert
        assertTrue(response.isPresent());
        assertEquals("STMT-20240101-12345678", response.get().getStatementNumber());
    }

    @Test
    void getStatementById_NotFound() {
        // Arrange
        when(accountStatementRepository.findById(UUID.randomUUID())).thenReturn(Optional.empty());

        // Act
        Optional<StatementResponse> response = statementService.getStatementById(UUID.randomUUID());

        // Assert
        assertTrue(response.isEmpty());
    }

    @Test
    void getStatementsByAccountId_Success() {
        // Arrange
        List<AccountStatement> statements = List.of(existingStatement);
        when(accountStatementRepository.findByAccountIdOrderByGeneratedAtDesc(UUID.randomUUID()))
                .thenReturn(statements);

        // Act
        List<StatementResponse> responses = statementService.getStatementsByAccountId(UUID.randomUUID());

        // Assert
        assertEquals(1, responses.size());
        assertEquals("ACC-12345", responses.get(0).getAccountNumber());
    }

    @Test
    void getStatementsByDateRange_Success() {
        // Arrange
        List<AccountStatement> statements = List.of(existingStatement);
        when(accountStatementRepository.findByAccountIdAndStartDateGreaterThanEqualAndEndDateLessThanEqual(
                eq(UUID.randomUUID()), any(), any())).thenReturn(statements);

        // Act
        List<StatementResponse> responses = statementService.getStatementsByDateRange(
                UUID.randomUUID(), LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 31));

        // Assert
        assertEquals(1, responses.size());
        assertEquals(LocalDate.of(2024, 1, 1), responses.get(0).getStartDate());
    }

    @Test
    void getStatementsByDateRange_EmptyResult() {
        // Arrange
        when(accountStatementRepository.findByAccountIdAndStartDateGreaterThanEqualAndEndDateLessThanEqual(
                any(), any(), any())).thenReturn(List.of());

        // Act
        List<StatementResponse> responses = statementService.getStatementsByDateRange(
                UUID.randomUUID(), LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 31));

        // Assert
        assertTrue(responses.isEmpty());
    }
}
