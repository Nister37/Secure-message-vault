package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.business.services.MessageService;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.business.domain.EncryptedMessage;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.dto.DecryptMessageRequest;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.dto.EncryptMessageRequest;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.mapper.MessageApiMapper;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.GlobalExceptionHandler;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.exception.MessageCryptoException;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.user.security.AuthenticatedUserPrincipal;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.SliceImpl;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.method.annotation.AuthenticationPrincipalArgumentResolver;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.Mockito.mock;

class MessageControllerTest {

    private static final UUID OWNER_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final AuthenticatedUserPrincipal USER =
            new AuthenticatedUserPrincipal(OWNER_ID, "pawel", "encoded-password", List.of());

    private MockMvc mockMvc;
    private MessageService messageService;
    private MessageApiMapper messageApiMapper;

    @BeforeEach
    void setUp() {
        messageService = mock(MessageService.class);
        messageApiMapper = Mappers.getMapper(MessageApiMapper.class);
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(new UsernamePasswordAuthenticationToken(
                USER,
                null,
                USER.getAuthorities()
        ));
        SecurityContextHolder.setContext(context);

        mockMvc = MockMvcBuilders
                .standaloneSetup(new MessageController(messageService, messageApiMapper))
                .setCustomArgumentResolvers(new AuthenticationPrincipalArgumentResolver())
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void encryptsMessagesThroughJsonEndpoint() throws Exception {
        when(messageService.encrypt(OWNER_ID, "REST secret"))
                .thenReturn(new EncryptedMessage(OWNER_ID, "encrypted"));

        mockMvc.perform(post("/api/messages/encrypt")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":"REST secret"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("encrypted"))
                .andExpect(jsonPath("$.message", not(is("REST secret"))));

        verify(messageService).encrypt(OWNER_ID, "REST secret");
    }

    @Test
    void decryptsOwnedMessagesThroughJsonEndpoint() throws Exception {
        when(messageService.decrypt(OWNER_ID, "encrypted"))
                .thenReturn("REST secret");

        mockMvc.perform(post("/api/messages/decrypt")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":"encrypted"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("REST secret"));

        verify(messageService).decrypt(OWNER_ID, "encrypted");
    }

    @Test
    void returnsOwnedMessageHistory() throws Exception {
        when(messageService.history(OWNER_ID, 1))
                .thenReturn(new SliceImpl<>(
                        List.of(new EncryptedMessage(OWNER_ID, "encrypted")),
                        PageRequest.of(1, 10),
                        true
                ));

        mockMvc.perform(get("/api/messages").param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.messages[0].id").isNotEmpty())
                .andExpect(jsonPath("$.messages[0].message").value("encrypted"))
                .andExpect(jsonPath("$.messages[0].createdAt").isNotEmpty())
                .andExpect(jsonPath("$.hasMore").value(true));

        verify(messageService).history(OWNER_ID, 1);
    }

    @Test
    void rejectsBlankAndOversizedMessages() throws Exception {
        mockMvc.perform(post("/api/messages/encrypt")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":" "}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.fieldErrors.message").value("Message is required"));

        mockMvc.perform(post("/api/messages/encrypt")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\""
                                + "a".repeat(EncryptMessageRequest.MAX_MESSAGE_CHARACTERS + 1)
                                + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.message")
                        .value("Message must not exceed 10000 characters"));

        mockMvc.perform(post("/api/messages/decrypt")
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
        when(messageService.decrypt(OWNER_ID, "invalid Base64!"))
                .thenThrow(new MessageCryptoException("Message could not be decrypted"));

        mockMvc.perform(post("/api/messages/decrypt")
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
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"))
                .andExpect(jsonPath("$.message").value("Request body is malformed"));
    }
}
