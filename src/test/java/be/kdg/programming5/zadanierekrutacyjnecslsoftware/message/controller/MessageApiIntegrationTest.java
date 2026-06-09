package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller;

import com.jayway.jsonpath.JsonPath;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.persistence.EncryptedMessageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class MessageApiIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private EncryptedMessageRepository messageRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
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
                                {"message":"REST secret"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").isString())
                .andExpect(jsonPath("$.message", not(is("REST secret"))))
                .andReturn();

        String encryptedMessage = JsonPath.read(
                encryptResult.getResponse().getContentAsString(),
                "$.message"
        );

        mockMvc.perform(get("/api/messages").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.messages[0].message").value(encryptedMessage))
                .andExpect(jsonPath("$.hasMore").value(false));

        mockMvc.perform(post("/api/messages/decrypt")
                        .session(session)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":"%s"}
                                """.formatted(encryptedMessage)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("REST secret"));
    }

    @Test
    void rejectsUnauthenticatedMessageAccess() throws Exception {
        mockMvc.perform(get("/api/messages"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    void exposesHealthWithoutAuthentication() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void exposesCsrfTokenWithoutAuthentication() throws Exception {
        mockMvc.perform(get("/api/csrf"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.headerName").value("X-XSRF-TOKEN"))
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void rejectsInvalidLogin() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"pawel","password":"wrong-password"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"));
    }

    @Test
    void logoutInvalidatesSession() throws Exception {
        MockHttpSession session = login("pawel", "password123");

        mockMvc.perform(post("/api/auth/logout")
                        .session(session)
                        .with(csrf()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/messages").session(session))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    void doesNotDecryptAnotherUsersMessage() throws Exception {
        MockHttpSession ownerSession = login("pawel", "password123");
        MockHttpSession otherSession = login("tomasz", "password123");

        MvcResult encryptResult = mockMvc.perform(post("/api/messages/encrypt")
                        .session(ownerSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":"owned secret"}
                                """))
                .andExpect(status().isOk())
                .andReturn();

        String encryptedMessage = JsonPath.read(
                encryptResult.getResponse().getContentAsString(),
                "$.message"
        );

        mockMvc.perform(post("/api/messages/decrypt")
                        .session(otherSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":"%s"}
                                """.formatted(encryptedMessage)))
                .andExpect(status().is(422))
                .andExpect(jsonPath("$.code").value("DECRYPTION_FAILED"));
    }

    @Test
    void doesNotShowAnotherUsersHistory() throws Exception {
        MockHttpSession ownerSession = login("pawel", "password123");
        MockHttpSession otherSession = login("tomasz", "password123");

        mockMvc.perform(post("/api/messages/encrypt")
                        .session(ownerSession)
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":"pawel secret"}
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/messages").session(otherSession))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.messages").isEmpty());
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
        assertNotNull(session);
        return session;
    }

    @Test
    void rejectsUnsafeRequestsWithoutCsrfToken() throws Exception {
        MockHttpSession session = login("pawel", "password123");

        mockMvc.perform(post("/api/messages/encrypt")
                        .session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"message":"CSRF should block this"}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }
}
