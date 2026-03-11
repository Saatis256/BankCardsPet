package com.example.bankcards.service;

import com.example.bankcards.dto.CardRequest;
import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.Role;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.CardNotFoundException;
import com.example.bankcards.repository.CardRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardServiceTest {
    
    @Mock
    private CardRepository cardRepository;
    
    @Mock
    private UserService userService;
    
    @Mock
    private EncryptionService encryptionService;
    
    @InjectMocks
    private CardService cardService;
    
    private User testUser;
    private Card testCard;
    
    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@test.com")
                .roles(Set.of(Role.USER))
                .build();
        
        testCard = Card.builder()
                .id(1L)
                .cardNumber("encrypted_1234567890123456")
                .maskedNumber("**** **** **** 3456")
                .owner(testUser)
                .cardHolderName("Test User")
                .expiryDate(LocalDate.now().plusYears(2))
                .status(CardStatus.ACTIVE)
                .balance(BigDecimal.valueOf(1000.00))
                .cvv("encrypted_123")
                .build();
    }
    
    @Test
    void createCard_ShouldCreateCardSuccessfully() {
        // Given
        CardRequest request = new CardRequest(
                "1234567890123456",
                "Test User",
                "12/25",
                "123",
                BigDecimal.valueOf(1000.00),
                null
        );
        
        when(userService.getUserByUsername("testuser")).thenReturn(testUser);
        when(encryptionService.encrypt(anyString())).thenReturn("encrypted_value");
        when(encryptionService.maskCardNumber(anyString())).thenReturn("**** **** **** 3456");
        when(cardRepository.existsByCardNumber(anyString())).thenReturn(false);
        when(cardRepository.save(any(Card.class))).thenReturn(testCard);
        
        // When
        CardResponse response = cardService.createCard(request, "testuser");
        
        // Then
        assertThat(response).isNotNull();
        assertThat(response.getMaskedNumber()).isEqualTo("**** **** **** 3456");
        assertThat(response.getBalance()).isEqualByComparingTo(BigDecimal.valueOf(1000.00));
        verify(cardRepository, times(1)).save(any(Card.class));
    }
    
    @Test
    void getCardById_WhenCardExists_ShouldReturnCard() {
        // Given
        when(cardRepository.findByIdAndOwnerId(1L, 1L)).thenReturn(Optional.of(testCard));
        when(userService.getUserByUsername("testuser")).thenReturn(testUser);
        
        // When
        CardResponse response = cardService.getCardById(1L, "testuser");
        
        // Then
        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getMaskedNumber()).isEqualTo("**** **** **** 3456");
    }
    
    @Test
    void getCardById_WhenCardNotFound_ShouldThrowException() {
        // Given
        when(userService.getUserByUsername("testuser")).thenReturn(testUser);
        when(cardRepository.findByIdAndOwnerId(99L, 1L)).thenReturn(Optional.empty());
        
        // When/Then
        assertThatThrownBy(() -> cardService.getCardById(99L, "testuser"))
                .isInstanceOf(CardNotFoundException.class)
                .hasMessageContaining("Card not found");
    }
    
    @Test
    void blockCard_ShouldChangeStatusToBlocked() {
        // Given
        when(userService.getUserByUsername("testuser")).thenReturn(testUser);
        when(cardRepository.findByIdAndOwnerId(1L, 1L)).thenReturn(Optional.of(testCard));
        when(cardRepository.save(any(Card.class))).thenReturn(testCard);
        
        // When
        CardResponse response = cardService.blockCard(1L, "testuser");
        
        // Then
        verify(cardRepository, times(1)).save(any(Card.class));
    }
    
    @Test
    void activateCard_WhenCardNotExpired_ShouldActivate() {
        // Given
        testCard.setStatus(CardStatus.BLOCKED);
        when(cardRepository.findById(1L)).thenReturn(Optional.of(testCard));
        when(cardRepository.save(any(Card.class))).thenReturn(testCard);
        
        // When
        CardResponse response = cardService.activateCard(1L);
        
        // Then
        verify(cardRepository, times(1)).save(any(Card.class));
    }
    
    @Test
    void deleteCard_WhenCardExists_ShouldDelete() {
        // Given
        when(cardRepository.existsById(1L)).thenReturn(true);
        
        // When
        cardService.deleteCard(1L);
        
        // Then
        verify(cardRepository, times(1)).deleteById(1L);
    }
    
    @Test
    void deleteCard_WhenCardNotFound_ShouldThrowException() {
        // Given
        when(cardRepository.existsById(99L)).thenReturn(false);
        
        // When/Then
        assertThatThrownBy(() -> cardService.deleteCard(99L))
                .isInstanceOf(CardNotFoundException.class);
    }
}
