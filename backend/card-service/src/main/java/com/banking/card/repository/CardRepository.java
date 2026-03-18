package com.banking.card.repository;
import com.banking.card.entity.Card;
import com.banking.card.entity.CardStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CardRepository extends JpaRepository<Card, UUID> {
    Optional<Card> findByCardNumber(String cardNumber);
    List<Card> findByUserId(UUID userId);
    List<Card> findByUserIdAndStatus(UUID userId, CardStatus status);
}
