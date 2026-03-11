package com.example.bankcards.controller;

import com.example.bankcards.dto.CardRequest;
import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.service.CardService;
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
@RequestMapping("/api/cards")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Cards", description = "Card management APIs for users")
public class CardController {
    
    private final CardService cardService;
    
    @GetMapping("/my")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get my cards", description = "Get all cards owned by current user with pagination and filtering")
    public ResponseEntity<Page<CardResponse>> getMyCards(
            Authentication authentication,
            @Parameter(description = "Filter by card status") @RequestParam(required = false) CardStatus status,
            @Parameter(description = "Page number (0-indexed)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort by field") @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Sort direction") @RequestParam(defaultValue = "DESC") Sort.Direction direction
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        Page<CardResponse> cards = cardService.getUserCards(authentication.getName(), status, pageable);
        return ResponseEntity.ok(cards);
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Get card by ID", description = "Get card details by ID (only own cards)")
    public ResponseEntity<CardResponse> getCardById(
            @PathVariable Long id,
            Authentication authentication
    ) {
        CardResponse card = cardService.getCardById(id, authentication.getName());
        return ResponseEntity.ok(card);
    }
    
    @PostMapping("/{id}/block")
    @PreAuthorize("hasRole('USER')")
    @Operation(summary = "Block card", description = "Request to block own card")
    public ResponseEntity<CardResponse> blockCard(
            @PathVariable Long id,
            Authentication authentication
    ) {
        CardResponse card = cardService.blockCard(id, authentication.getName());
        return ResponseEntity.ok(card);
    }
}
