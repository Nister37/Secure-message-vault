package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.business.MessageService;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.business.StoredMessage;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.dto.DecryptMessageRequest;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.dto.EncryptMessageRequest;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.dto.MessageHistoryItemResponse;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.dto.MessageHistoryResponse;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.dto.MessageResponse;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.exception.InvalidEncryptedMessageException;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.exception.MessageCryptoException;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.user.security.AuthenticatedUserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/messages", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class MessageController {
    private final MessageService messageService;

    @PostMapping(path = "/encrypt", consumes = MediaType.APPLICATION_JSON_VALUE)
    public MessageResponse encrypt(
            @AuthenticationPrincipal AuthenticatedUserPrincipal user,
            @Valid @RequestBody EncryptMessageRequest request
    ) {
        StoredMessage encryptedMessage = messageService.encrypt(user.id(), request.message());
        return new MessageResponse(encryptedMessage.message());
    }

    @PostMapping(path = "/decrypt", consumes = MediaType.APPLICATION_JSON_VALUE)
    public MessageResponse decrypt(
            @AuthenticationPrincipal AuthenticatedUserPrincipal user,
            @Valid @RequestBody DecryptMessageRequest request
    ) {
        try {
            return new MessageResponse(messageService.decrypt(user.id(), request.message()));
        } catch (MessageCryptoException exception) {
            throw new InvalidEncryptedMessageException(exception);
        }
    }

    @GetMapping
    public MessageHistoryResponse history(@AuthenticationPrincipal AuthenticatedUserPrincipal user) {
        return new MessageHistoryResponse(messageService.history(user.id())
                .stream()
                .map(MessageHistoryItemResponse::from)
                .toList());
    }
}
