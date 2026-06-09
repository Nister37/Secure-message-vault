package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.business.services;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.crypto.MessageCipher;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.business.domain.EncryptedMessage;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.exception.MessageCryptoException;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.persistence.EncryptedMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Message use-case service.
 *
 * <p>Encryption creates a new stored message for the current user. Decryption
 * first checks that the encrypted value belongs to that same user, so a valid
 * ciphertext copied from another account is rejected before decryption.</p>
 */
@Service
@RequiredArgsConstructor
public class MessageService {
    private static final int HISTORY_PAGE_SIZE = 10;

    private final MessageCipher messageCipher;
    private final EncryptedMessageRepository messageRepository;

    @Transactional
    public EncryptedMessage encrypt(UUID ownerId, String plaintext) {
        return messageRepository.save(new EncryptedMessage(
                ownerId,
                messageCipher.encrypt(plaintext)
        ));
    }

    @Transactional(readOnly = true)
    public String decrypt(UUID ownerId, String encryptedMessage) {
        if (!messageRepository.existsByOwnerIdAndEncryptedMessage(ownerId, encryptedMessage)) {
            throw new MessageCryptoException("Message could not be decrypted");
        }

        return messageCipher.decrypt(encryptedMessage);
    }

    @Transactional(readOnly = true)
    public Slice<EncryptedMessage> history(UUID ownerId, int page) {
        return messageRepository.findByOwnerIdOrderByCreatedAtDescIdDesc(
                        ownerId,
                        PageRequest.of(page, HISTORY_PAGE_SIZE)
                );
    }
}
