package com.example.bankcards.controller;

import com.example.bankcards.dto.TransactionResponse;
import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.service.TransferService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transfers")
@RequiredArgsConstructor
@PreAuthorize("hasRole('USER')")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Transfers", description = "Transfer management APIs")
public class TransferController {
    
    private final TransferService transferService;
    
    @PostMapping
    @Operation(summary = "Transfer money", description = "Transfer money between own cards")
    public ResponseEntity<TransactionResponse> transfer(
            @Valid @RequestBody TransferRequest request,
            Authentication authentication
    ) {
        TransactionResponse transaction = transferService.transfer(request, authentication.getName());
        return ResponseEntity.ok(transaction);
    }
    
    @GetMapping("/my")
    @Operation(summary = "Get my transactions", description = "Get all transactions for current user")
    public ResponseEntity<Page<TransactionResponse>> getMyTransactions(
            Authentication authentication,
            @Parameter(description = "Page number (0-indexed)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<TransactionResponse> transactions = transferService.getUserTransactions(
                authentication.getName(), 
                pageable
        );
        return ResponseEntity.ok(transactions);
    }
    
    @GetMapping("/card/{cardId}")
    @Operation(summary = "Get card transactions", description = "Get all transactions for a specific card")
    public ResponseEntity<Page<TransactionResponse>> getCardTransactions(
            @PathVariable Long cardId,
            Authentication authentication,
            @Parameter(description = "Page number (0-indexed)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<TransactionResponse> transactions = transferService.getCardTransactions(
                cardId,
                authentication.getName(),
                pageable
        );
        return ResponseEntity.ok(transactions);
    }
}
