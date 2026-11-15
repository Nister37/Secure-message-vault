package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.GlobalExceptionHandler;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.domain.UserId;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.dto.SliceResponse;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.dto.DecryptMessageRequest;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.dto.EncryptMessageRequest;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.mapper.MessageApiMapperImpl;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.domain.EncryptedMessage;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.exception.MessageCryptoException;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.ports.in.DecryptMessageUseCase;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.ports.in.EncryptMessageUseCase;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.ports.in.ListUserMessagesUseCase;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.user.security.AuthenticatedUserPrincipal;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.user.security.SecurityConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MessageController.class)
@AutoConfigureMockMvc
@Import({SecurityConfiguration.class, MessageApiMapperImpl.class, GlobalExceptionHandler.class, MessageControllerTest.TestSecurityConfig.class})
class MessageControllerTest {

    @TestConfiguration
    @EnableWebSecurity
    static class TestSecurityConfig {
    }

    private static final UUID OWNER_ID =
            UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UserId USER_ID = UserId.of(OWNER_ID);

    private static final AuthenticatedUserPrincipal USER = new AuthenticatedUserPrincipal(
            OWNER_ID,
            "pawel",
            "encoded",
            List.of(new SimpleGrantedAuthority("ROLE_USER"))
    );

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EncryptMessageUseCase encryptMessageUseCase;

    @MockitoBean
    private DecryptMessageUseCase decryptMessageUseCase;

    @MockitoBean
    private ListUserMessagesUseCase listUserMessagesUseCase;

    @Test
    void encryptsPlaintextThroughJsonEndpoint() throws Exception {
        when(encryptMessageUseCase.encrypt(USER_ID, "REST secret"))
                .thenReturn(new EncryptedMessage(USER_ID, "encrypted"));

        mockMvc.perform(post("/api/messages/encrypt")
                        .with(user(USER))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":"REST secret"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("encrypted"))
                .andExpect(jsonPath("$.message", not(is("REST secret"))));

        verify(encryptMessageUseCase).encrypt(USER_ID, "REST secret");
    }

    @Test
    void decryptsOwnedMessagesThroughJsonEndpoint() throws Exception {
        when(decryptMessageUseCase.decrypt(USER_ID, "encrypted"))
                .thenReturn("REST secret");

        mockMvc.perform(post("/api/messages/decrypt")
                        .with(user(USER))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":"encrypted"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("REST secret"));

        verify(decryptMessageUseCase).decrypt(USER_ID, "encrypted");
    }

    @Test
    void returnsOwnedMessageHistory() throws Exception {
        when(listUserMessagesUseCase.history(USER_ID, 1))
                .thenReturn(new SliceResponse<>(
                        List.of(new EncryptedMessage(USER_ID, "encrypted")),
                        true
                ));

        mockMvc.perform(get("/api/messages")
                        .with(user(USER))
                        .param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.messages[0].id").isNotEmpty())
                .andExpect(jsonPath("$.messages[0].message").value("encrypted"))
                .andExpect(jsonPath("$.messages[0].createdAt").isNotEmpty())
                .andExpect(jsonPath("$.hasMore").value(true));

        verify(listUserMessagesUseCase).history(USER_ID, 1);
    }

    @Test
    void rejectsBlankAndOversizedMessages() throws Exception {
        mockMvc.perform(post("/api/messages/encrypt")
                        .with(user(USER))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":" "}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.fieldErrors.message").value("Message is required"));

        mockMvc.perform(post("/api/messages/encrypt")
                        .with(user(USER))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\""
                                + "a".repeat(EncryptMessageRequest.MAX_MESSAGE_CHARACTERS + 1)
                                + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.message")
                        .value("Message must not exceed 10000 characters"));

        mockMvc.perform(post("/api/messages/decrypt")
                        .with(user(USER))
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
    void returnsGenericErrorForInvalidCiphertext() throws Exception {
        when(decryptMessageUseCase.decrypt(USER_ID, "invalid Base64!"))
                .thenThrow(new MessageCryptoException("Message could not be decrypted"));

        mockMvc.perform(post("/api/messages/decrypt")
                        .with(user(USER))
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
    void returnsStableErrorForMalformedJson() throws Exception {
        mockMvc.perform(post("/api/messages/encrypt")
                        .with(user(USER))
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"))
                .andExpect(jsonPath("$.message").value("Request body is malformed"));
    }
}
