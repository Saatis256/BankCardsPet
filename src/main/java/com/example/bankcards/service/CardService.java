package com.example.bankcards.service;

import com.example.bankcards.dto.CardRequest;
import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.CardNotFoundException;
import com.example.bankcards.exception.UnauthorizedException;
import com.example.bankcards.repository.CardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class CardService {
    
    private final CardRepository cardRepository;
    private final UserService userService;
    private final EncryptionService encryptionService;
    
    @Transactional
    public CardResponse createCard(CardRequest request, String username) {
        User owner;
        
        // Если указан ownerId (только для админа), создаем карту для другого пользователя
        if (request.getOwnerId() != null) {
            owner = userService.getUserById(request.getOwnerId());
        } else {
            owner = userService.getUserByUsername(username);
        }
        
        // Проверка существования карты
        String encryptedCardNumber = encryptionService.encrypt(request.getCardNumber());
        if (cardRepository.existsByCardNumber(encryptedCardNumber)) {
            throw new RuntimeException("Card with this number already exists");
        }
        
        // Парсинг даты истечения
        LocalDate expiryDate = parseExpiryDate(request.getExpiryDate());
        
        Card card = Card.builder()
                .cardNumber(encryptedCardNumber)
                .maskedNumber(encryptionService.maskCardNumber(request.getCardNumber()))
                .owner(owner)
                .cardHolderName(request.getCardHolderName())
                .expiryDate(expiryDate)
                .cvv(encryptionService.encrypt(request.getCvv()))
                .status(CardStatus.ACTIVE)
                .balance(request.getInitialBalance())
                .build();
        
        Card savedCard = cardRepository.save(card);
        return mapToResponse(savedCard);
    }
    
    @Transactional(readOnly = true)
    public Page<CardResponse> getUserCards(String username, CardStatus status, Pageable pageable) {
        User user = userService.getUserByUsername(username);
        Page<Card> cards;
        
        if (status != null) {
            cards = cardRepository.findByOwnerIdAndStatus(user.getId(), status, pageable);
        } else {
            cards = cardRepository.findByOwnerId(user.getId(), pageable);
        }
        
        return cards.map(this::mapToResponse);
    }
    
    @Transactional(readOnly = true)
    public Page<CardResponse> getAllCards(CardStatus status, Pageable pageable) {
        Page<Card> cards;
        
        if (status != null) {
            cards = cardRepository.findAllByStatus(status, pageable);
        } else {
            cards = cardRepository.findAll(pageable);
        }
        
        return cards.map(this::mapToResponse);
    }
    
    @Transactional(readOnly = true)
    public CardResponse getCardById(Long id, String username) {
        User user = userService.getUserByUsername(username);
        Card card = cardRepository.findByIdAndOwnerId(id, user.getId())
                .orElseThrow(() -> new CardNotFoundException("Card not found or you don't have access"));
        
        return mapToResponse(card);
    }
    
    @Transactional
    public CardResponse blockCard(Long id, String username) {
        User user = userService.getUserByUsername(username);
        Card card = cardRepository.findByIdAndOwnerId(id, user.getId())
                .orElseThrow(() -> new CardNotFoundException("Card not found or you don't have access"));
        
        card.setStatus(CardStatus.BLOCKED);
        Card updatedCard = cardRepository.save(card);
        
        return mapToResponse(updatedCard);
    }
    
    @Transactional
    public CardResponse activateCard(Long id) {
        Card card = cardRepository.findById(id)
                .orElseThrow(() -> new CardNotFoundException("Card not found"));
        
        if (card.isExpired()) {
            throw new RuntimeException("Cannot activate expired card");
        }
        
        card.setStatus(CardStatus.ACTIVE);
        Card updatedCard = cardRepository.save(card);
        
        return mapToResponse(updatedCard);
    }
    
    @Transactional
    public void deleteCard(Long id) {
        if (!cardRepository.existsById(id)) {
            throw new CardNotFoundException("Card not found");
        }
        cardRepository.deleteById(id);
    }
    
    @Transactional(readOnly = true)
    public Card getCardEntityById(Long id) {
        return cardRepository.findById(id)
                .orElseThrow(() -> new CardNotFoundException("Card not found"));
    }
    
    @Transactional(readOnly = true)
    public void verifyCardOwnership(Long cardId, String username) {
        User user = userService.getUserByUsername(username);
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new CardNotFoundException("Card not found"));
        
        if (!card.getOwner().getId().equals(user.getId())) {
            throw new UnauthorizedException("You don't have access to this card");
        }
    }
    
    private LocalDate parseExpiryDate(String expiryDate) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/yy");
            String[] parts = expiryDate.split("/");
            int month = Integer.parseInt(parts[0]);
            int year = 2000 + Integer.parseInt(parts[1]);
            
            return LocalDate.of(year, month, 1).plusMonths(1).minusDays(1);
        } catch (Exception e) {
            throw new RuntimeException("Invalid expiry date format. Use MM/YY");
        }
    }
    
    private CardResponse mapToResponse(Card card) {
        return CardResponse.builder()
                .id(card.getId())
                .maskedNumber(card.getMaskedNumber())
                .cardHolderName(card.getCardHolderName())
                .expiryDate(card.getExpiryDate())
                .status(card.getStatus())
                .balance(card.getBalance())
                .ownerUsername(card.getOwner().getUsername())
                .createdAt(card.getCreatedAt())
                .updatedAt(card.getUpdatedAt())
                .build();
    }
}
