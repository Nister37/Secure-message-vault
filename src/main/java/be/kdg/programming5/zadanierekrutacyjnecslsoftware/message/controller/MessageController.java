package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.business.MessageCipher;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.dto.DecryptMessageRequest;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.dto.EncryptMessageRequest;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.dto.MessageResponse;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.exception.InvalidEncryptedMessageException;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.exception.MessageCryptoException;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/messages", produces = MediaType.APPLICATION_JSON_VALUE)
public class MessageController {
    private final MessageCipher messageCipher;
    public MessageController(MessageCipher messageCipher) {
        this.messageCipher = messageCipher;
    }

    @PostMapping(path = "/encrypt", consumes = MediaType.APPLICATION_JSON_VALUE)
    public MessageResponse encrypt(@Valid @RequestBody EncryptMessageRequest request) {
        return new MessageResponse(messageCipher.encrypt(request.message()));
    }

    @PostMapping(path = "/decrypt", consumes = MediaType.APPLICATION_JSON_VALUE)
    public MessageResponse decrypt(@Valid @RequestBody DecryptMessageRequest request) {
        try {
            return new MessageResponse(messageCipher.decrypt(request.message()));
        } catch (MessageCryptoException exception) {
            throw new InvalidEncryptedMessageException(exception);
        }
    }
}
