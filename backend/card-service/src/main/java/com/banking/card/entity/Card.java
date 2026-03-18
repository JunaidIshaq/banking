package com.banking.card.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "cards")
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class Card {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(unique = true, nullable = false)
    private String cardNumber;
    private UUID userId;
    private UUID accountId;
    @Enumerated(EnumType.STRING)
    private CardType cardType;
    @Enumerated(EnumType.STRING)
    private CardStatus status;
    private String cardholderName;
    private LocalDate expiryDate;
    private String cvv;
    private BigDecimal creditLimit;
    private BigDecimal availableBalance;
    private BigDecimal usedBalance;
    private LocalDate issueDate;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        issueDate = LocalDate.now();
        if (status == null) status = CardStatus.ACTIVE;
    }
}
