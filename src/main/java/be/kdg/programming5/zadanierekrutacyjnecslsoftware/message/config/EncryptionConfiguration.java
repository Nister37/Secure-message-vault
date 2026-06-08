package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.config;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.business.AesGcmMessageCipher;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.business.MessageCipher;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.exception.CryptoConfigurationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

/**
 * Loads the persistent application key outside the console demonstration.
 */
@Configuration
@Profile("!console-demo")
public class EncryptionConfiguration {

    private static final int AES_KEY_LENGTH_BYTES = 16;

    @Bean
    MessageCipher messageCipher(@Value("${app.encryption.key}") String encodedKey) {
        byte[] keyBytes = decodeKey(encodedKey);
        return new AesGcmMessageCipher(new SecretKeySpec(keyBytes, "AES"));
    }

    private byte[] decodeKey(String encodedKey) {
        if (encodedKey == null || encodedKey.isBlank()) {
            throw new CryptoConfigurationException(
                    "APP_ENCRYPTION_KEY must contain a Base64-encoded 128-bit AES key"
            );
        }

        try {
            byte[] keyBytes = Base64.getDecoder().decode(encodedKey);
            if (keyBytes.length != AES_KEY_LENGTH_BYTES) {
                throw new CryptoConfigurationException(
                        "APP_ENCRYPTION_KEY must decode to exactly 16 bytes"
                );
            }
            return keyBytes;
        } catch (IllegalArgumentException exception) {
            throw new CryptoConfigurationException(
                    "APP_ENCRYPTION_KEY must be valid Base64", exception
            );
        }
    }
}
