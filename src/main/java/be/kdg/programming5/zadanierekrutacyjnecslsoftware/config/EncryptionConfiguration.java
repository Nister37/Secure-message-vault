package be.kdg.programming5.zadanierekrutacyjnecslsoftware.config;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.adapter.out.crypto.AesGcmMessageCipher;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.adapter.out.crypto.MessageCipher;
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
    private static final String KEY_ERROR_MESSAGE =
            "APP_ENCRYPTION_KEY must contain a Base64-encoded 128-bit AES key";

    @Bean
    MessageCipher messageCipher(@Value("${app.encryption.key}") String encodedKey) {
        byte[] keyBytes = decodeKey(encodedKey);
        return new AesGcmMessageCipher(new SecretKeySpec(keyBytes, "AES"));
    }

    private byte[] decodeKey(String encodedKey) {
        if (encodedKey == null || encodedKey.isBlank()) {
            throw new CryptoConfigurationException(KEY_ERROR_MESSAGE);
        }

        try {
            byte[] keyBytes = Base64.getDecoder().decode(encodedKey);
            if (keyBytes.length != AES_KEY_LENGTH_BYTES) {
                throw new CryptoConfigurationException(KEY_ERROR_MESSAGE);
            }
            return keyBytes;
        } catch (IllegalArgumentException exception) {
            throw new CryptoConfigurationException(KEY_ERROR_MESSAGE, exception);
        }
    }
}
