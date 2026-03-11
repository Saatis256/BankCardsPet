package com.example.bankcards.service;

import com.example.bankcards.dto.TransactionResponse;
import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.Transaction;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.InsufficientBalanceException;
import com.example.bankcards.exception.InvalidTransferException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {
    
    @Mock
    private CardRepository cardRepository;
    
    @Mock
    private TransactionRepository transactionRepository;
    
    @Mock
    private CardService cardService;
    
    @InjectMocks
    private TransferService transferService;
    
    private Card fromCard;
    private Card toCard;
    private User testUser;
    
    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .username("testuser")
                .build();
        
        fromCard = Card.builder()
                .id(1L)
                .maskedNumber("**** **** **** 1234")
                .owner(testUser)
                .status(CardStatus.ACTIVE)
                .balance(BigDecimal.valueOf(1000.00))
                .expiryDate(LocalDate.now().plusYears(2))
                .build();
        
        toCard = Card.builder()
                .id(2L)
                .maskedNumber("**** **** **** 5678")
                .owner(testUser)
                .status(CardStatus.ACTIVE)
                .balance(BigDecimal.valueOf(500.00))
                .expiryDate(LocalDate.now().plusYears(2))
                .build();
    }
    
    @Test
    void transfer_WithValidData_ShouldTransferSuccessfully() {
        // Given
        TransferRequest request = new TransferRequest(
                1L,
                2L,
                BigDecimal.valueOf(100.00),
                "Test transfer"
        );
        
        Transaction savedTransaction = Transaction.builder()
                .id(1L)
                .fromCard(fromCard)
                .toCard(toCard)
                .amount(request.getAmount())
                .build();
        
        doNothing().when(cardService).verifyCardOwnership(anyLong(), anyString());
        when(cardService.getCardEntityById(1L)).thenReturn(fromCard);
        when(cardService.getCardEntityById(2L)).thenReturn(toCard);
        when(transactionRepository.save(any(Transaction.class))).thenReturn(savedTransaction);
        
        // When
        TransactionResponse response = transferService.transfer(request, "testuser");
        
        // Then
        assertThat(response).isNotNull();
        assertThat(fromCard.getBalance()).isEqualByComparingTo(BigDecimal.valueOf(900.00));
        assertThat(toCard.getBalance()).isEqualByComparingTo(BigDecimal.valueOf(600.00));
        verify(cardRepository, times(2)).save(any(Card.class));
        verify(transactionRepository, times(1)).save(any(Transaction.class));
    }
    
    @Test
    void transfer_WithInsufficientBalance_ShouldThrowException() {
        // Given
        TransferRequest request = new TransferRequest(
                1L,
                2L,
                BigDecimal.valueOf(2000.00),
                "Test transfer"
        );
        
        doNothing().when(cardService).verifyCardOwnership(anyLong(), anyString());
        when(cardService.getCardEntityById(1L)).thenReturn(fromCard);
        when(cardService.getCardEntityById(2L)).thenReturn(toCard);
        
        // When/Then
        assertThatThrownBy(() -> transferService.transfer(request, "testuser"))
                .isInstanceOf(InsufficientBalanceException.class)
                .hasMessageContaining("Insufficient balance");
        
        verify(cardRepository, never()).save(any(Card.class));
        verify(transactionRepository, never()).save(any(Transaction.class));
    }
    
    @Test
    void transfer_ToSameCard_ShouldThrowException() {
        // Given
        TransferRequest request = new TransferRequest(
                1L,
                1L,
                BigDecimal.valueOf(100.00),
                "Test transfer"
        );
        
        doNothing().when(cardService).verifyCardOwnership(anyLong(), anyString());
        when(cardService.getCardEntityById(1L)).thenReturn(fromCard);
        
        // When/Then
        assertThatThrownBy(() -> transferService.transfer(request, "testuser"))
                .isInstanceOf(InvalidTransferException.class)
                .hasMessageContaining("Cannot transfer to the same card");
    }
    
    @Test
    void transfer_WithBlockedCard_ShouldThrowException() {
        // Given
        fromCard.setStatus(CardStatus.BLOCKED);
        TransferRequest request = new TransferRequest(
                1L,
                2L,
                BigDecimal.valueOf(100.00),
                "Test transfer"
        );
        
        doNothing().when(cardService).verifyCardOwnership(anyLong(), anyString());
        when(cardService.getCardEntityById(1L)).thenReturn(fromCard);
        when(cardService.getCardEntityById(2L)).thenReturn(toCard);
        
        // When/Then
        assertThatThrownBy(() -> transferService.transfer(request, "testuser"))
                .isInstanceOf(InvalidTransferException.class)
                .hasMessageContaining("not active");
    }
}
