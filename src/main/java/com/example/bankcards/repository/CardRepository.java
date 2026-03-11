package com.example.bankcards.repository;

import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CardRepository extends JpaRepository<Card, Long> {
    
    Page<Card> findByOwnerId(Long ownerId, Pageable pageable);
    
    List<Card> findByOwnerId(Long ownerId);
    
    Optional<Card> findByIdAndOwnerId(Long id, Long ownerId);
    
    Optional<Card> findByMaskedNumber(String maskedNumber);
    
    boolean existsByCardNumber(String cardNumber);
    
    @Query("SELECT c FROM Card c WHERE c.owner.id = :ownerId " +
           "AND (:status IS NULL OR c.status = :status)")
    Page<Card> findByOwnerIdAndStatus(
        @Param("ownerId") Long ownerId,
        @Param("status") CardStatus status,
        Pageable pageable
    );
    
    @Query("SELECT c FROM Card c WHERE " +
           "(:status IS NULL OR c.status = :status)")
    Page<Card> findAllByStatus(
        @Param("status") CardStatus status,
        Pageable pageable
    );
}
