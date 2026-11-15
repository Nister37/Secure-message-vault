package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller;

import com.jayway.jsonpath.JsonPath;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.adapters.out.persistence.SpringDataEncryptedMessageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class MessageApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SpringDataEncryptedMessageRepository messageRepository;

    @BeforeEach
    void setUp() {
        messageRepository.deleteAll();
    }

    @Test
    void logsInAndStoresEncryptedMessagesForThatUser() throws Exception {
        MockHttpSession session = login("pawel", "password123");

        MvcResult encryptResult = mockMvc.perform(post("/api/messages/encrypt")
                        .session(session)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":"private recruitment note"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.message", not(is("private recruitment note"))))
                .andReturn();

        String encryptedMessage = JsonPath.read(
                encryptResult.getResponse().getContentAsString(),
                "$.message"
        );

        mockMvc.perform(get("/api/messages").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.messages[0].message").value(encryptedMessage))
                .andExpect(jsonPath("$.messages[0].createdAt").isNotEmpty())
                .andExpect(jsonPath("$.hasMore").value(false));

        mockMvc.perform(post("/api/messages/decrypt")
                        .session(session)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":"%s"}
                                """.formatted(encryptedMessage)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("private recruitment note"));
    }

    @Test
    void rejectsAnonymousAccessToMessageEndpoints() throws Exception {
        mockMvc.perform(post("/api/messages/encrypt")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":"hello"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"))
                .andExpect(jsonPath("$.message").value("Authentication is required"));

        mockMvc.perform(post("/api/messages/decrypt")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":"AQIDBAUGBwgJCgsMDQ4PEA=="}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"))
                .andExpect(jsonPath("$.message").value("Authentication is required"));

        mockMvc.perform(get("/api/messages"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"))
                .andExpect(jsonPath("$.message").value("Authentication is required"));
    }

    @Test
    void rejectsUnsafeRequestsWithoutCsrfToken() throws Exception {
        MockHttpSession session = login("pawel", "password123");

        mockMvc.perform(post("/api/messages/encrypt")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":"hello"}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"))
                .andExpect(jsonPath("$.message").value("Access is denied"));
    }

    @Test
    void preventsOneUserFromDecryptingAnotherUsersCiphertext() throws Exception {
        MockHttpSession pawelSession = login("pawel", "password123");
        MockHttpSession tomaszSession = login("tomasz", "password123");

        MvcResult encryptResult = mockMvc.perform(post("/api/messages/encrypt")
                        .session(pawelSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":"pawel secret"}
                                """))
                .andExpect(status().isOk())
                .andReturn();

        String encryptedMessage = JsonPath.read(
                encryptResult.getResponse().getContentAsString(),
                "$.message"
        );

        mockMvc.perform(post("/api/messages/decrypt")
                        .session(tomaszSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":"%s"}
                                """.formatted(encryptedMessage)))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.code").value("DECRYPTION_FAILED"))
                .andExpect(jsonPath("$.message").value("Message could not be decrypted"));
    }

    private MockHttpSession login(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"%s","password":"%s"}
                                """.formatted(username, password)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(username))
                .andReturn();

        MockHttpSession session = (MockHttpSession) result.getRequest().getSession(false);
        assertNotNull(session, "session must not be null after login");
        return session;
    }
}
