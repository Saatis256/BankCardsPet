package com.example.bankcards.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Service
public class EncryptionService {
    
    private static final String ALGORITHM = "AES";
    
    @Value("${encryption.secret-key}")
    private String secretKey;
    
    public String encrypt(String data) {
        try {
            SecretKeySpec keySpec = new SecretKeySpec(
                adjustKeyLength(secretKey).getBytes(StandardCharsets.UTF_8),
                ALGORITHM
            );
            
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, keySpec);
            
            byte[] encryptedBytes = cipher.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(encryptedBytes);
        } catch (Exception e) {
            throw new RuntimeException("Error encrypting data", e);
        }
    }
    
    public String decrypt(String encryptedData) {
        try {
            SecretKeySpec keySpec = new SecretKeySpec(
                adjustKeyLength(secretKey).getBytes(StandardCharsets.UTF_8),
                ALGORITHM
            );
            
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.DECRYPT_MODE, keySpec);
            
            byte[] decodedBytes = Base64.getDecoder().decode(encryptedData);
            byte[] decryptedBytes = cipher.doFinal(decodedBytes);
            
            return new String(decryptedBytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new RuntimeException("Error decrypting data", e);
        }
    }
    
    public String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) {
            return "****";
        }
        
        String lastFour = cardNumber.substring(cardNumber.length() - 4);
        return "**** **** **** " + lastFour;
    }
    
    private String adjustKeyLength(String key) {
        // AES требует ключ длиной 16, 24 или 32 байта
        if (key.length() >= 32) {
            return key.substring(0, 32);
        } else if (key.length() >= 24) {
            return key.substring(0, 24);
        } else if (key.length() >= 16) {
            return key.substring(0, 16);
        } else {
            // Дополняем ключ до 16 байт
            return String.format("%-16s", key).replace(' ', '0');
        }
    }
}
