package com.banking.card.controller;
import com.banking.card.entity.Card;
import com.banking.card.entity.CardType;
import com.banking.card.service.CardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/cards")
@RequiredArgsConstructor
public class CardController {
    private final CardService cardService;
    
    @PostMapping("/issue")
    public ResponseEntity<Card> issueCard(
            @RequestBody Map<String, Object> request,
            @RequestHeader("X-User-Id") UUID userId) {
        Card card = cardService.issueCard(
            userId, UUID.fromString(request.get("accountId").toString()),
            CardType.valueOf(request.get("cardType").toString()),
            new BigDecimal(request.get("creditLimit").toString()),
            request.get("cardholderName").toString()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(card);
    }
    
    @GetMapping
    public ResponseEntity<List<Card>> getUserCards(@RequestHeader("X-User-Id") UUID userId) {
        return ResponseEntity.ok(cardService.getUserCards(userId));
    }
    
    @GetMapping("/{cardId}")
    public ResponseEntity<Card> getCard(
            @PathVariable("cardId") UUID cardId,
            @RequestHeader("X-User-Id") UUID userId) {
        return ResponseEntity.ok(cardService.getCard(cardId, userId));
    }
    
    @PostMapping("/{cardId}/block")
    public ResponseEntity<Card> blockCard(
            @PathVariable("cardId") UUID cardId,
            @RequestHeader("X-User-Id") UUID userId) {
        return ResponseEntity.ok(cardService.blockCard(cardId, userId));
    }
}
