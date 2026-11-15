package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.mapper;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.domain.UserId;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.dto.DecryptMessageRequest;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.dto.EncryptMessageRequest;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.dto.MessageHistoryItemResponse;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.dto.MessageResponse;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.domain.EncryptedMessage;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.ports.in.DecryptMessageCommand;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.ports.in.EncryptMessageCommand;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * Maps between API external DTOs and internal domain command/response models.
 * Serves as the Anti-Corruption Layer (ACL) for the inbound message controller.
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface MessageApiMapper {

    @Mapping(target = "ownerId", source = "ownerId")
    @Mapping(target = "plaintext", source = "request.message")
    EncryptMessageCommand toCommand(UserId ownerId, EncryptMessageRequest request);

    @Mapping(target = "ownerId", source = "ownerId")
    @Mapping(target = "encryptedMessage", source = "request.message")
    DecryptMessageCommand toCommand(UserId ownerId, DecryptMessageRequest request);

    @Mapping(target = "message", source = "encryptedMessage")
    MessageResponse toMessageResponse(EncryptedMessage message);

    @Mapping(target = "message", source = "encryptedMessage")
    MessageHistoryItemResponse toHistoryItemResponse(EncryptedMessage message);

    List<MessageHistoryItemResponse> toHistoryItemResponses(List<EncryptedMessage> messages);
}
