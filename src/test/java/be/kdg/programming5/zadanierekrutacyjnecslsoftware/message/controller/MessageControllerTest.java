package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.TestHelper;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.GlobalExceptionHandler;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.dto.SliceResponse;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.dto.DecryptMessageRequest;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.dto.EncryptMessageRequest;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.mapper.MessageApiMapperImpl;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.domain.EncryptedMessage;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.exception.MessageCryptoException;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.ports.in.DecryptMessageCommand;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.ports.in.DecryptMessageUseCase;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.ports.in.EncryptMessageCommand;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.ports.in.EncryptMessageUseCase;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.ports.in.ListUserMessagesUseCase;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.test.WithMockCustomUser;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.user.security.SecurityConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.springframework.boot.webmvc.test.autoconfigure.MockMvcBuilderCustomizer;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

@WebMvcTest(MessageController.class)
@AutoConfigureMockMvc
@Import({SecurityConfiguration.class, MessageApiMapperImpl.class, GlobalExceptionHandler.class, MessageControllerTest.SecurityMockMvcConfig.class})
class MessageControllerTest {

    @TestConfiguration
    static class SecurityMockMvcConfig {
        @Bean
        MockMvcBuilderCustomizer securityMockMvcBuilderCustomizer() {
            return builder -> builder.apply(springSecurity());
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EncryptMessageUseCase encryptMessageUseCase;

    @MockitoBean
    private DecryptMessageUseCase decryptMessageUseCase;

    @MockitoBean
    private ListUserMessagesUseCase listUserMessagesUseCase;

    @Test
    @WithMockCustomUser
    void encryptsPlaintextThroughJsonEndpoint() throws Exception {
        EncryptMessageCommand expectedCommand = TestHelper.encryptCommand(TestHelper.DEFAULT_USER_ID, "REST secret");
        when(encryptMessageUseCase.encrypt(expectedCommand))
                .thenReturn(TestHelper.encryptedMessage(TestHelper.DEFAULT_USER_ID, "encrypted"));

        mockMvc.perform(post("/api/messages/encrypt")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":"REST secret"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("encrypted"))
                .andExpect(jsonPath("$.message", not(is("REST secret"))));

        verify(encryptMessageUseCase).encrypt(expectedCommand);
    }

    @Test
    @WithMockCustomUser
    void decryptsOwnedMessagesThroughJsonEndpoint() throws Exception {
        DecryptMessageCommand expectedCommand = TestHelper.decryptCommand(TestHelper.DEFAULT_USER_ID, "encrypted");
        when(decryptMessageUseCase.decrypt(expectedCommand))
                .thenReturn("REST secret");

        mockMvc.perform(post("/api/messages/decrypt")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":"encrypted"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("REST secret"));

        verify(decryptMessageUseCase).decrypt(expectedCommand);
    }

    @Test
    @WithMockCustomUser
    void returnsOwnedMessageHistory() throws Exception {
        when(listUserMessagesUseCase.history(TestHelper.DEFAULT_USER_ID, 1))
                .thenReturn(new SliceResponse<>(
                        List.of(TestHelper.encryptedMessage(TestHelper.DEFAULT_USER_ID, "encrypted")),
                        true
                ));

        mockMvc.perform(get("/api/messages")
                        .param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.messages[0].id").isNotEmpty())
                .andExpect(jsonPath("$.messages[0].message").value("encrypted"))
                .andExpect(jsonPath("$.messages[0].createdAt").isNotEmpty())
                .andExpect(jsonPath("$.hasMore").value(true));

        verify(listUserMessagesUseCase).history(TestHelper.DEFAULT_USER_ID, 1);
    }

    @Test
    @WithMockCustomUser
    void rejectsBlankAndOversizedMessages() throws Exception {
        mockMvc.perform(post("/api/messages/encrypt")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":" "}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.fieldErrors.message").value("Message is required"));

        mockMvc.perform(post("/api/messages/encrypt")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\""
                                + "a".repeat(EncryptMessageRequest.MAX_MESSAGE_CHARACTERS + 1)
                                + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.message")
                        .value("Message must not exceed 10000 characters"));

        mockMvc.perform(post("/api/messages/decrypt")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\""
                                + "a".repeat(
                                DecryptMessageRequest.MAX_ENCRYPTED_MESSAGE_CHARACTERS + 1
                        )
                                + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.message")
                        .value("Encrypted message must not exceed 54000 characters"));
    }

    @Test
    @WithMockCustomUser
    void returnsGenericErrorForInvalidCiphertext() throws Exception {
        DecryptMessageCommand expectedCommand = TestHelper.decryptCommand(TestHelper.DEFAULT_USER_ID, "invalid Base64!");
        when(decryptMessageUseCase.decrypt(expectedCommand))
                .thenThrow(new MessageCryptoException("Message could not be decrypted"));

        mockMvc.perform(post("/api/messages/decrypt")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":"invalid Base64!"}
                                """))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.code").value("DECRYPTION_FAILED"))
                .andExpect(jsonPath("$.message").value("Message could not be decrypted"))
                .andExpect(jsonPath("$.fieldErrors").isEmpty());
    }

    @Test
    @WithMockCustomUser
    void returnsStableErrorForMalformedJson() throws Exception {
        mockMvc.perform(post("/api/messages/encrypt")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"))
                .andExpect(jsonPath("$.message").value("Request body is malformed"));
    }

    @Test
    void rejectsUnauthenticatedRequests() throws Exception {
        mockMvc.perform(get("/api/messages"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/messages/encrypt")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":"secret"}
                                """))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/messages/decrypt")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":"encrypted"}
                                """))
                .andExpect(status().isUnauthorized());
    }
}
