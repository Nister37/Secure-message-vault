package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.business;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.exception.MessageCryptoException;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.persistence.EncryptedMessageEntity;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.persistence.EncryptedMessageRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class MessageService {
    private static final int HISTORY_LIMIT = 20;

    private final MessageCipher messageCipher;
    private final EncryptedMessageRepository messageRepository;

    public MessageService(
            MessageCipher messageCipher,
            EncryptedMessageRepository messageRepository
    ) {
        this.messageCipher = messageCipher;
        this.messageRepository = messageRepository;
    }

    @Transactional
    public StoredMessage encrypt(UUID ownerId, String plaintext) {
        EncryptedMessageEntity savedMessage = messageRepository.save(new EncryptedMessageEntity(
                ownerId,
                messageCipher.encrypt(plaintext)
        ));

        return toStoredMessage(savedMessage);
    }

    @Transactional(readOnly = true)
    public String decrypt(UUID ownerId, String encryptedMessage) {
        if (!messageRepository.existsByOwnerIdAndEncryptedMessage(ownerId, encryptedMessage)) {
            throw new MessageCryptoException("Message could not be decrypted");
        }

        return messageCipher.decrypt(encryptedMessage);
    }

    @Transactional(readOnly = true)
    public List<StoredMessage> history(UUID ownerId) {
        return messageRepository.findByOwnerIdOrderByCreatedAtDescIdDesc(
                        ownerId,
                        PageRequest.of(0, HISTORY_LIMIT)
                )
                .stream()
                .map(this::toStoredMessage)
                .toList();
    }

    private StoredMessage toStoredMessage(EncryptedMessageEntity message) {
        return new StoredMessage(
                message.getId(),
                message.getEncryptedMessage(),
                message.getCreatedAt()
        );
    }
}
