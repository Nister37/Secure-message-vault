package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.adapters.out.crypto;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.crypto.MessageCipher;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.exception.MessageCryptoException;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.ports.out.CipherEnginePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Outbound cryptographic adapter implementing {@link CipherEnginePort}.
 * Wraps AES-GCM cipher operations and catches/translates any low-level cryptographic
 * exceptions into domain exceptions without leaking cipher details.
 */
@Component
@RequiredArgsConstructor
public class AesGcmCipherAdapter implements CipherEnginePort {

    private final MessageCipher messageCipher;

    @Override
    public String encrypt(String plaintext) {
        try {
            return messageCipher.encrypt(plaintext);
        } catch (MessageCryptoException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new MessageCryptoException("Message encryption failed", exception);
        }
    }

    @Override
    public String decrypt(String encryptedMessage) {
        try {
            return messageCipher.decrypt(encryptedMessage);
        } catch (MessageCryptoException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new MessageCryptoException("Message decryption failed", exception);
        }
    }
}
