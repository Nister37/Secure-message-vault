package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.business.services.MessageService;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.business.domain.EncryptedMessage;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.dto.DecryptMessageRequest;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.dto.EncryptMessageRequest;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.dto.MessageHistoryResponse;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.dto.MessageResponse;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.mapper.MessageApiMapper;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.exception.InvalidEncryptedMessageException;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.exception.MessageCryptoException;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.user.security.AuthenticatedUserPrincipal;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Slice;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/messages", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class MessageController {
    private final MessageService messageService;
    private final MessageApiMapper messageApiMapper;

    @PostMapping(path = "/encrypt", consumes = MediaType.APPLICATION_JSON_VALUE)
    public MessageResponse encrypt(
            @AuthenticationPrincipal AuthenticatedUserPrincipal user,
            @Valid @RequestBody EncryptMessageRequest request
    ) {
        EncryptedMessage encryptedMessage = messageService.encrypt(user.getId(), request.message());
        return messageApiMapper.toMessageResponse(encryptedMessage);
    }

    @PostMapping(path = "/decrypt", consumes = MediaType.APPLICATION_JSON_VALUE)
    public MessageResponse decrypt(
            @AuthenticationPrincipal AuthenticatedUserPrincipal user,
            @Valid @RequestBody DecryptMessageRequest request
    ) {
        try {
            return new MessageResponse(messageService.decrypt(user.getId(), request.message()));
        } catch (MessageCryptoException exception) {
            throw new InvalidEncryptedMessageException(exception);
        }
    }

    @GetMapping
    public MessageHistoryResponse history(
            @AuthenticationPrincipal AuthenticatedUserPrincipal user,
            @RequestParam(defaultValue = "0") @Min(0) int page
    ) {
        Slice<EncryptedMessage> history = messageService.history(user.getId(), page);
        return new MessageHistoryResponse(
                messageApiMapper.toHistoryItemResponses(history.getContent()),
                history.hasNext()
        );
    }
}
