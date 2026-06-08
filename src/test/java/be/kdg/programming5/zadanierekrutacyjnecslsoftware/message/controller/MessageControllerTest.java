package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.business.AesGcmMessageCipher;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.business.MessageCipher;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.dto.DecryptMessageRequest;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.dto.EncryptMessageRequest;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.exception.GlobalExceptionHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import javax.crypto.spec.SecretKeySpec;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class MessageControllerTest {

    private MockMvc mockMvc;
    private MessageCipher messageCipher;

    @BeforeEach
    void setUp() {
        messageCipher = new AesGcmMessageCipher(new SecretKeySpec(new byte[16], "AES"));
        mockMvc = MockMvcBuilders
                .standaloneSetup(new MessageController(messageCipher))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void encryptsAndDecryptsMessagesThroughJsonEndpoints() throws Exception {
        String encryptedMessage = messageCipher.encrypt("REST secret");

        mockMvc.perform(post("/api/messages/encrypt")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":"REST secret"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").isString())
                .andExpect(jsonPath("$.message", not(is("REST secret"))));

        mockMvc.perform(post("/api/messages/decrypt")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":"%s"}
                                """.formatted(encryptedMessage)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("REST secret"));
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
    void acceptsEncryptedOutputProducedFromMaximumUnicodePlaintext() throws Exception {
        String maximumUnicodePlaintext =
                "\u0800".repeat(EncryptMessageRequest.MAX_MESSAGE_CHARACTERS);
        String encryptedMessage = messageCipher.encrypt(maximumUnicodePlaintext);

        mockMvc.perform(post("/api/messages/decrypt")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":"%s"}
                                """.formatted(encryptedMessage)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value(maximumUnicodePlaintext));
    }

    @Test
    void returnsGenericErrorForInvalidCiphertext() throws Exception {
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
