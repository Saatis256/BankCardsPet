package com.example.bankcards.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class EncryptionServiceTest {
    
    private EncryptionService encryptionService;
    
    @BeforeEach
    void setUp() {
        encryptionService = new EncryptionService();
        ReflectionTestUtils.setField(encryptionService, "secretKey", "TestSecretKey123");
    }
    
    @Test
    void encrypt_ShouldEncryptData() {
        // Given
        String originalData = "1234567890123456";
        
        // When
        String encrypted = encryptionService.encrypt(originalData);
        
        // Then
        assertThat(encrypted).isNotNull();
        assertThat(encrypted).isNotEqualTo(originalData);
    }
    
    @Test
    void decrypt_ShouldDecryptEncryptedData() {
        // Given
        String originalData = "1234567890123456";
        String encrypted = encryptionService.encrypt(originalData);
        
        // When
        String decrypted = encryptionService.decrypt(encrypted);
        
        // Then
        assertThat(decrypted).isEqualTo(originalData);
    }
    
    @Test
    void maskCardNumber_ShouldMaskCardCorrectly() {
        // Given
        String cardNumber = "1234567890123456";
        
        // When
        String masked = encryptionService.maskCardNumber(cardNumber);
        
        // Then
        assertThat(masked).isEqualTo("**** **** **** 3456");
    }
    
    @Test
    void maskCardNumber_WithShortNumber_ShouldReturnMask() {
        // Given
        String cardNumber = "12";
        
        // When
        String masked = encryptionService.maskCardNumber(cardNumber);
        
        // Then
        assertThat(masked).isEqualTo("****");
    }
    
    @Test
    void encryptAndDecrypt_ShouldWorkWithCyrillic() {
        // Given
        String originalData = "Иван Иванов";
        
        // When
        String encrypted = encryptionService.encrypt(originalData);
        String decrypted = encryptionService.decrypt(encrypted);
        
        // Then
        assertThat(decrypted).isEqualTo(originalData);
    }
}
