package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.business.CurrentUserProvider;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.business.MessageService;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.business.StoredMessage;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.dto.DecryptMessageRequest;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.dto.EncryptMessageRequest;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.dto.MessageHistoryItemResponse;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.dto.MessageHistoryResponse;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.dto.MessageResponse;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.exception.InvalidEncryptedMessageException;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.exception.MessageCryptoException;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping(path = "/api/messages", produces = MediaType.APPLICATION_JSON_VALUE)
public class MessageController {
    private final MessageService messageService;
    private final CurrentUserProvider currentUserProvider;

    public MessageController(MessageService messageService, CurrentUserProvider currentUserProvider) {
        this.messageService = messageService;
        this.currentUserProvider = currentUserProvider;
    }

    @PostMapping(path = "/encrypt", consumes = MediaType.APPLICATION_JSON_VALUE)
    public MessageResponse encrypt(@Valid @RequestBody EncryptMessageRequest request) {
        UUID ownerId = currentUserProvider.currentUserId();
        StoredMessage encryptedMessage = messageService.encrypt(ownerId, request.message());
        return new MessageResponse(encryptedMessage.message());
    }

    @PostMapping(path = "/decrypt", consumes = MediaType.APPLICATION_JSON_VALUE)
    public MessageResponse decrypt(@Valid @RequestBody DecryptMessageRequest request) {
        try {
            UUID ownerId = currentUserProvider.currentUserId();
            return new MessageResponse(messageService.decrypt(ownerId, request.message()));
        } catch (MessageCryptoException exception) {
            throw new InvalidEncryptedMessageException(exception);
        }
    }

    @GetMapping
    public MessageHistoryResponse history() {
        UUID ownerId = currentUserProvider.currentUserId();
        return new MessageHistoryResponse(messageService.history(ownerId)
                .stream()
                .map(MessageHistoryItemResponse::from)
                .toList());
    }
}
