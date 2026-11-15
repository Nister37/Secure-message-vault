package be.kdg.programming5.zadanierekrutacyjnecslsoftware.config;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.adapter.out.crypto.AesGcmMessageCipher;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.adapter.out.crypto.MessageCipher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.security.NoSuchAlgorithmException;

@Configuration
@Profile("console-demo")
public class ConsoleEncryptionConfiguration {

    @Bean
    MessageCipher consoleMessageCipher() {
        return new AesGcmMessageCipher(generateTemporaryKey());
    }

    private SecretKey generateTemporaryKey() {
        try {
            KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
            keyGenerator.init(128);
            return keyGenerator.generateKey();
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("AES is not available", exception);
        }
    }
}
