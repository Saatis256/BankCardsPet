package com.example.bankcards.controller;

import com.example.bankcards.dto.CardRequest;
import com.example.bankcards.dto.CardResponse;
import com.example.bankcards.entity.CardStatus;
import com.example.bankcards.entity.User;
import com.example.bankcards.service.CardService;
import com.example.bankcards.service.UserService;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Admin", description = "Administrative APIs for managing cards and users")
public class AdminController {
    
    private final CardService cardService;
    private final UserService userService;
    
    // Card Management
    
    @PostMapping("/cards")
    @Operation(summary = "Create card", description = "Create a new card for a user")
    public ResponseEntity<CardResponse> createCard(
            @Valid @RequestBody CardRequest request,
            Authentication authentication
    ) {
        CardResponse card = cardService.createCard(request, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(card);
    }
    
    @GetMapping("/cards")
    @Operation(summary = "Get all cards", description = "Get all cards in the system with pagination and filtering")
    public ResponseEntity<Page<CardResponse>> getAllCards(
            @Parameter(description = "Filter by card status") @RequestParam(required = false) CardStatus status,
            @Parameter(description = "Page number (0-indexed)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort by field") @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Sort direction") @RequestParam(defaultValue = "DESC") Sort.Direction direction
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        Page<CardResponse> cards = cardService.getAllCards(status, pageable);
        return ResponseEntity.ok(cards);
    }
    
    @PutMapping("/cards/{id}/activate")
    @Operation(summary = "Activate card", description = "Activate a blocked card")
    public ResponseEntity<CardResponse> activateCard(@PathVariable Long id) {
        CardResponse card = cardService.activateCard(id);
        return ResponseEntity.ok(card);
    }
    
    @DeleteMapping("/cards/{id}")
    @Operation(summary = "Delete card", description = "Delete a card from the system")
    public ResponseEntity<Void> deleteCard(@PathVariable Long id) {
        cardService.deleteCard(id);
        return ResponseEntity.noContent().build();
    }
    
    // User Management
    
    @GetMapping("/users")
    @Operation(summary = "Get all users", description = "Get all users in the system")
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }
    
    @GetMapping("/users/{id}")
    @Operation(summary = "Get user by ID", description = "Get user details by ID")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        User user = userService.getUserById(id);
        return ResponseEntity.ok(user);
    }
    
    @DeleteMapping("/users/{id}")
    @Operation(summary = "Delete user", description = "Delete a user from the system")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
