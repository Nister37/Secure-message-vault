package be.kdg.programming5.zadanierekrutacyjnecslsoftware;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.common.UserId;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.adapter.in.rest.DecryptMessageRequest;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.adapter.in.rest.EncryptMessageRequest;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.domain.aggregate.EncryptedMessage;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.port.in.command.DecryptMessageCommand;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.port.in.command.EncryptMessageCommand;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.user.controller.dto.AuthRequest;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.user.security.AuthenticatedUserPrincipal;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Object Mother pattern test helper providing reusable factory methods
 * for domain entities, principals, commands, and API payloads.
 */
@Component
public class TestHelper {

    public static final UUID DEFAULT_UUID = UUID.fromString("11111111-1111-1111-1111-111111111111");
    public static final UserId DEFAULT_USER_ID = UserId.of(DEFAULT_UUID);
    public static final UUID OTHER_UUID = UUID.fromString("22222222-2222-2222-2222-222222222222");
    public static final UserId OTHER_USER_ID = UserId.of(OTHER_UUID);
    public static final String DEFAULT_USERNAME = "pawel";
    public static final String DEFAULT_RAW_KEY_BASE64 = "AAECAwQFBgcICQoLDA0ODw==";

    public static UserId defaultUserId() {
        return DEFAULT_USER_ID;
    }

    public static UserId otherUserId() {
        return OTHER_USER_ID;
    }

    public static UserId userId(String uuid) {
        return UserId.fromString(uuid);
    }

    public static AuthenticatedUserPrincipal defaultPrincipal() {
        return principal(DEFAULT_UUID, DEFAULT_USERNAME, "USER");
    }

    public static AuthenticatedUserPrincipal otherPrincipal() {
        return principal(OTHER_UUID, "tomasz", "USER");
    }

    public static AuthenticatedUserPrincipal principal(UUID id, String username, String role) {
        return new AuthenticatedUserPrincipal(
                id,
                username,
                "encodedPassword",
                List.of(new SimpleGrantedAuthority("ROLE_" + role))
        );
    }

    public static EncryptedMessage encryptedMessage(String ciphertext) {
        return encryptedMessage(DEFAULT_USER_ID, ciphertext);
    }

    public static EncryptedMessage encryptedMessage(UserId ownerId, String ciphertext) {
        return new EncryptedMessage(ownerId, ciphertext);
    }

    public static EncryptedMessage encryptedMessage(UUID id, UserId ownerId, String ciphertext, Instant createdAt) {
        return new EncryptedMessage(id, ownerId, ciphertext, createdAt);
    }

    public static EncryptMessageRequest encryptRequest(String plaintext) {
        return new EncryptMessageRequest(plaintext);
    }

    public static DecryptMessageRequest decryptRequest(String ciphertext) {
        return new DecryptMessageRequest(ciphertext);
    }

    public static EncryptMessageCommand encryptCommand(UserId ownerId, String plaintext) {
        return new EncryptMessageCommand(ownerId, plaintext);
    }

    public static DecryptMessageCommand decryptCommand(UserId ownerId, String ciphertext) {
        return new DecryptMessageCommand(ownerId, ciphertext);
    }

    public static AuthRequest authRequest(String username, String password) {
        return new AuthRequest(username, password);
    }

    public static AuthRequest defaultAuthRequest() {
        return new AuthRequest(DEFAULT_USERNAME, "password123");
    }
}
