package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.mapper;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.domain.EncryptedMessage;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.dto.MessageHistoryItemResponse;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.dto.MessageResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * Maps the internal message model to API response DTOs.
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface MessageApiMapper {

    @Mapping(target = "message", source = "encryptedMessage")
    MessageResponse toMessageResponse(EncryptedMessage message);

    @Mapping(target = "message", source = "encryptedMessage")
    MessageHistoryItemResponse toHistoryItemResponse(EncryptedMessage message);

    List<MessageHistoryItemResponse> toHistoryItemResponses(List<EncryptedMessage> messages);
}
