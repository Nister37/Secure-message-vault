package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.dto.SliceResponse;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.dto.DecryptMessageRequest;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.dto.EncryptMessageRequest;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.dto.MessageHistoryResponse;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.dto.MessageResponse;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.mapper.MessageApiMapper;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.domain.EncryptedMessage;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.exception.InvalidEncryptedMessageException;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.exception.MessageCryptoException;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.ports.in.DecryptMessageCommand;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.ports.in.DecryptMessageUseCase;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.ports.in.EncryptMessageCommand;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.ports.in.EncryptMessageUseCase;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.ports.in.ListUserMessagesUseCase;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.user.security.AuthenticatedUserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Messages", description = "Endpoints for encrypting, decrypting, and viewing message history")
@RestController
@RequestMapping(path = "/api/messages", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class MessageController {
    private final EncryptMessageUseCase encryptMessageUseCase;
    private final DecryptMessageUseCase decryptMessageUseCase;
    private final ListUserMessagesUseCase listUserMessagesUseCase;
    private final MessageApiMapper messageApiMapper;

    @Operation(summary = "Encrypt message", description = "Encrypts a plaintext message and stores it for the authenticated user")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Message encrypted successfully"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "401", description = "Unauthenticated")
    })
    @PostMapping(path = "/encrypt", consumes = MediaType.APPLICATION_JSON_VALUE)
    public MessageResponse encrypt(
            @AuthenticationPrincipal AuthenticatedUserPrincipal user,
            @Valid @RequestBody EncryptMessageRequest request
    ) {
        EncryptMessageCommand command = messageApiMapper.toCommand(user.getUserId(), request);
        EncryptedMessage encryptedMessage = encryptMessageUseCase.encrypt(command);
        return messageApiMapper.toMessageResponse(encryptedMessage);
    }

    @Operation(summary = "Decrypt message", description = "Decrypts a ciphertext message owned by the authenticated user")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Message decrypted successfully"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "401", description = "Unauthenticated"),
            @ApiResponse(responseCode = "422", description = "Decryption failed or invalid ciphertext")
    })
    @PostMapping(path = "/decrypt", consumes = MediaType.APPLICATION_JSON_VALUE)
    public MessageResponse decrypt(
            @AuthenticationPrincipal AuthenticatedUserPrincipal user,
            @Valid @RequestBody DecryptMessageRequest request
    ) {
        try {
            DecryptMessageCommand command = messageApiMapper.toCommand(user.getUserId(), request);
            return new MessageResponse(decryptMessageUseCase.decrypt(command));
        } catch (MessageCryptoException exception) {
            throw new InvalidEncryptedMessageException(exception);
        }
    }

    @Operation(summary = "Message history", description = "Retrieves paginated history of encrypted messages for the authenticated user")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Message history retrieved"),
            @ApiResponse(responseCode = "401", description = "Unauthenticated")
    })
    @GetMapping
    public MessageHistoryResponse history(
            @AuthenticationPrincipal AuthenticatedUserPrincipal user,
            @RequestParam(defaultValue = "0") @Min(0) int page
    ) {
        SliceResponse<EncryptedMessage> history = listUserMessagesUseCase.history(user.getUserId(), page);
        return new MessageHistoryResponse(
                messageApiMapper.toHistoryItemResponses(history.content()),
                history.hasNext()
        );
    }
}
