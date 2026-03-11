package com.example.bankcards.service;

import com.example.bankcards.dto.TransactionResponse;
import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.Transaction;
import com.example.bankcards.entity.TransactionStatus;
import com.example.bankcards.exception.InsufficientBalanceException;
import com.example.bankcards.exception.InvalidTransferException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TransferService {
    
    private final CardRepository cardRepository;
    private final TransactionRepository transactionRepository;
    private final CardService cardService;
    
    @Transactional
    public TransactionResponse transfer(TransferRequest request, String username) {
        // Проверяем владение обеими картами
        cardService.verifyCardOwnership(request.getFromCardId(), username);
        cardService.verifyCardOwnership(request.getToCardId(), username);
        
        // Получаем карты
        Card fromCard = cardService.getCardEntityById(request.getFromCardId());
        Card toCard = cardService.getCardEntityById(request.getToCardId());
        
        // Проверки
        validateTransfer(fromCard, toCard, request);
        
        // Выполняем перевод
        fromCard.setBalance(fromCard.getBalance().subtract(request.getAmount()));
        toCard.setBalance(toCard.getBalance().add(request.getAmount()));
        
        cardRepository.save(fromCard);
        cardRepository.save(toCard);
        
        // Сохраняем транзакцию
        Transaction transaction = Transaction.builder()
                .fromCard(fromCard)
                .toCard(toCard)
                .amount(request.getAmount())
                .status(TransactionStatus.COMPLETED)
                .description(request.getDescription())
                .build();
        
        Transaction savedTransaction = transactionRepository.save(transaction);
        
        return mapToResponse(savedTransaction);
    }
    
    @Transactional(readOnly = true)
    public Page<TransactionResponse> getUserTransactions(String username, Pageable pageable) {
        var user = cardService.getCardEntityById(1L).getOwner(); // Получаем пользователя через любую карту
        Long userId = user.getId();
        
        Page<Transaction> transactions = transactionRepository.findByUserId(userId, pageable);
        return transactions.map(this::mapToResponse);
    }
    
    @Transactional(readOnly = true)
    public Page<TransactionResponse> getCardTransactions(Long cardId, String username, Pageable pageable) {
        cardService.verifyCardOwnership(cardId, username);
        
        Page<Transaction> transactions = transactionRepository.findByCardId(cardId, pageable);
        return transactions.map(this::mapToResponse);
    }
    
    private void validateTransfer(Card fromCard, Card toCard, TransferRequest request) {
        // Проверка, что карты разные
        if (fromCard.getId().equals(toCard.getId())) {
            throw new InvalidTransferException("Cannot transfer to the same card");
        }
        
        // Проверка активности карты-отправителя
        if (!fromCard.isActive()) {
            throw new InvalidTransferException("Source card is not active");
        }
        
        // Проверка активности карты-получателя
        if (!toCard.isActive()) {
            throw new InvalidTransferException("Destination card is not active");
        }
        
        // Проверка баланса
        if (fromCard.getBalance().compareTo(request.getAmount()) < 0) {
            throw new InsufficientBalanceException("Insufficient balance on source card");
        }
    }
    
    private TransactionResponse mapToResponse(Transaction transaction) {
        return TransactionResponse.builder()
                .id(transaction.getId())
                .fromCardMaskedNumber(transaction.getFromCard().getMaskedNumber())
                .toCardMaskedNumber(transaction.getToCard().getMaskedNumber())
                .amount(transaction.getAmount())
                .status(transaction.getStatus())
                .description(transaction.getDescription())
                .createdAt(transaction.getCreatedAt())
                .build();
    }
}
