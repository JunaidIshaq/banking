package com.banking.card;

import com.banking.card.entity.Card;
import com.banking.card.entity.CardStatus;
import com.banking.card.entity.CardType;
import com.banking.card.repository.CardRepository;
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

    private final CardRepository cardRepository;

    @Override
    public void run(String... args) {
        if (cardRepository.count() == 0) {
            log.info("Loading dummy data for card-service...");
            List<Card> cards = Arrays.asList(
                // Cards for John Doe (userId: 11111111-1111-1111-1111-111111111111)
                Card.builder()
                    .cardNumber("4532-1111-1111-1111")
                    .userId(UUID.randomUUID())
                    .accountId(UUID.randomUUID())
                    .cardType(CardType.VISA)
                    .status(CardStatus.ACTIVE)
                    .cardholderName("JOHN DOE")
                    .expiryDate(LocalDate.now().plusYears(3))
                    .cvv("123")
                    .creditLimit(new BigDecimal("10000.00"))
                    .availableBalance(new BigDecimal("8000.00"))
                    .usedBalance(new BigDecimal("2000.00"))
                    .issueDate(LocalDate.now().minusMonths(6))
                    .build(),
                Card.builder()
                    .cardNumber("5412-2222-2222-2222")
                    .userId(UUID.randomUUID())
                    .accountId(UUID.randomUUID())
                    .cardType(CardType.MASTERCARD)
                    .status(CardStatus.ACTIVE)
                    .cardholderName("JOHN DOE")
                    .expiryDate(LocalDate.now().plusYears(4))
                    .cvv("456")
                    .creditLimit(new BigDecimal("5000.00"))
                    .availableBalance(new BigDecimal("3500.00"))
                    .usedBalance(new BigDecimal("1500.00"))
                    .issueDate(LocalDate.now().minusMonths(3))
                    .build(),
                    
                // Cards for Jane Smith (userId: 22222222-2222-2222-2222-222222222222)
                Card.builder()
                    .cardNumber("4532-3333-3333-3333")
                    .userId(UUID.randomUUID())
                    .accountId(UUID.randomUUID())
                    .cardType(CardType.VISA)
                    .status(CardStatus.ACTIVE)
                    .cardholderName("JANE SMITH")
                    .expiryDate(LocalDate.now().plusYears(2))
                    .cvv("789")
                    .creditLimit(new BigDecimal("15000.00"))
                    .availableBalance(new BigDecimal("12000.00"))
                    .usedBalance(new BigDecimal("3000.00"))
                    .issueDate(LocalDate.now().minusMonths(8))
                    .build(),
                    
                // Cards for Bob Wilson (userId: 33333333-3333-3333-3333-333333333333)
                Card.builder()
                    .cardNumber("5412-4444-4444-4444")
                    .userId(UUID.randomUUID())
                    .accountId(UUID.randomUUID())
                    .cardType(CardType.MASTERCARD)
                    .status(CardStatus.ACTIVE)
                    .cardholderName("BOB WILSON")
                    .expiryDate(LocalDate.now().plusYears(3))
                    .cvv("321")
                    .creditLimit(new BigDecimal("8000.00"))
                    .availableBalance(new BigDecimal("6500.00"))
                    .usedBalance(new BigDecimal("1500.00"))
                    .issueDate(LocalDate.now().minusMonths(5))
                    .build(),
                    
                // Cards for Alice Johnson (userId: 44444444-4444-4444-4444-444444444444)
                Card.builder()
                    .cardNumber("4532-5555-5555-5555")
                    .userId(UUID.randomUUID())
                    .accountId(UUID.randomUUID())
                    .cardType(CardType.VISA)
                    .status(CardStatus.ACTIVE)
                    .cardholderName("ALICE JOHNSON")
                    .expiryDate(LocalDate.now().plusYears(5))
                    .cvv("654")
                    .creditLimit(new BigDecimal("25000.00"))
                    .availableBalance(new BigDecimal("20000.00"))
                    .usedBalance(new BigDecimal("5000.00"))
                    .issueDate(LocalDate.now().minusMonths(12))
                    .build(),
                    
                // Card for Charlie Brown (Inactive user)
                Card.builder()
                    .cardNumber("5412-6666-6666-6666")
                    .userId(UUID.randomUUID())
                    .accountId(UUID.randomUUID())
                    .cardType(CardType.MASTERCARD)
                    .status(CardStatus.BLOCKED)
                    .cardholderName("CHARLIE BROWN")
                    .expiryDate(LocalDate.now().plusYears(1))
                    .cvv("987")
                    .creditLimit(new BigDecimal("3000.00"))
                    .availableBalance(new BigDecimal("3000.00"))
                    .usedBalance(BigDecimal.ZERO)
                    .issueDate(LocalDate.now().minusMonths(10))
                    .build(),
                    
                // Cards for Diana Prince
                Card.builder()
                    .cardNumber("4532-7777-7777-7777")
                    .userId(UUID.randomUUID())
                    .accountId(UUID.randomUUID())
                    .cardType(CardType.VISA)
                    .status(CardStatus.ACTIVE)
                    .cardholderName("DIANA PRINCE")
                    .expiryDate(LocalDate.now().plusYears(4))
                    .cvv("111")
                    .creditLimit(new BigDecimal("50000.00"))
                    .availableBalance(new BigDecimal("45000.00"))
                    .usedBalance(new BigDecimal("5000.00"))
                    .issueDate(LocalDate.now().minusMonths(18))
                    .build(),
                    
                // Card pending activation
                Card.builder()
                    .cardNumber("5412-8888-8888-8888")
                    .userId(UUID.randomUUID())
                    .accountId(UUID.randomUUID())
                    .cardType(CardType.MASTERCARD)
                    .status(CardStatus.PENDING)
                    .cardholderName("EDWARD NORTON")
                    .expiryDate(LocalDate.now().plusYears(3))
                    .cvv("222")
                    .creditLimit(new BigDecimal("5000.00"))
                    .availableBalance(new BigDecimal("5000.00"))
                    .usedBalance(BigDecimal.ZERO)
                    .issueDate(LocalDate.now())
                    .build(),
                    
                // Card for Fiona Gallagher
                Card.builder()
                    .cardNumber("4532-9999-9999-9999")
                    .userId(UUID.randomUUID())
                    .accountId(UUID.randomUUID())
                    .cardType(CardType.VISA)
                    .status(CardStatus.ACTIVE)
                    .cardholderName("FIONA GALLAGHER")
                    .expiryDate(LocalDate.now().plusYears(2))
                    .cvv("333")
                    .creditLimit(new BigDecimal("7500.00"))
                    .availableBalance(new BigDecimal("6000.00"))
                    .usedBalance(new BigDecimal("1500.00"))
                    .issueDate(LocalDate.now().minusMonths(4))
                    .build(),
                    
                // Expired card
                Card.builder()
                    .cardNumber("5412-0000-0000-0000")
                    .userId(UUID.randomUUID())
                    .accountId(UUID.randomUUID())
                    .cardType(CardType.MASTERCARD)
                    .status(CardStatus.EXPIRED)
                    .cardholderName("GEORGE MARTIN")
                    .expiryDate(LocalDate.now().minusMonths(6))
                    .cvv("444")
                    .creditLimit(new BigDecimal("10000.00"))
                    .availableBalance(new BigDecimal("10000.00"))
                    .usedBalance(BigDecimal.ZERO)
                    .issueDate(LocalDate.now().minusYears(4))
                    .build()
            );
            
            cardRepository.saveAll(cards);
            log.info("Successfully loaded {} cards", cards.size());
        } else {
            log.info("Cards already exist in database, skipping data load");
        }
    }
}
