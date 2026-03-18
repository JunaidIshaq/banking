package com.banking.card.service;
import com.banking.card.entity.Card;
import com.banking.card.entity.CardStatus;
import com.banking.card.entity.CardType;
import com.banking.card.repository.CardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CardService {
    private final CardRepository cardRepository;
    
    public Card issueCard(UUID userId, UUID accountId, CardType cardType, BigDecimal limit, String name) {
        String cardNumber = generateCardNumber();
        LocalDate expiry = LocalDate.now().plusYears(5);
        
        Card card = Card.builder()
            .cardNumber(cardNumber)
            .userId(userId)
            .accountId(accountId)
            .cardType(cardType)
            .cardholderName(name.toUpperCase())
            .expiryDate(expiry)
            .cvv(generateCVV())
            .creditLimit(limit)
            .availableBalance(limit)
            .usedBalance(BigDecimal.ZERO)
            .status(CardStatus.ACTIVE)
            .build();
        
        return cardRepository.save(card);
    }
    
    public List<Card> getUserCards(UUID userId) {
        return cardRepository.findByUserId(userId);
    }
    
    public Card getCard(UUID cardId, UUID userId) {
        return cardRepository.findById(cardId)
            .filter(c -> c.getUserId().equals(userId))
            .orElseThrow(() -> new RuntimeException("Card not found"));
    }
    
    public Card blockCard(UUID cardId, UUID userId) {
        Card card = getCard(cardId, userId);
        card.setStatus(CardStatus.BLOCKED);
        return cardRepository.save(card);
    }
    
    private String generateCardNumber() {
        return "4" + String.format("%015d", System.currentTimeMillis() % 1000000000000000L);
    }
    
    private String generateCVV() {
        return String.format("%03d", (int)(Math.random() * 1000));
    }
}
