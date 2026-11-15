package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.adapter.out.crypto;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.exception.MessageCryptoException;
import org.junit.jupiter.api.Test;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AesGcmMessageCipherTest {

    private static final byte[] VALID_128_BIT_KEY =
            "0123456789abcdef".getBytes(StandardCharsets.UTF_8);

    private final AesGcmMessageCipher cipher =
            new AesGcmMessageCipher(new SecretKeySpec(VALID_128_BIT_KEY, "AES"));

    @Test
    void rejectsKeysThatAreNot128BitAesKeys() {
        assertThatThrownBy(() -> new AesGcmMessageCipher(null))
                .isInstanceOf(NullPointerException.class);

        assertThatThrownBy(() -> new AesGcmMessageCipher(new SecretKeySpec(new byte[8], "AES")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("secretKey must be a 128-bit AES key");

        assertThatThrownBy(() -> new AesGcmMessageCipher(new SecretKeySpec(VALID_128_BIT_KEY, "DES")))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("secretKey must be a 128-bit AES key");
    }

    @Test
    void encryptsAndDecryptsBackToTheOriginalMessage() {
        String plaintext = "Recruitment task test message with Polish characters: Zażółć gęślą jaźń";

        String encrypted = cipher.encrypt(plaintext);
        String decrypted = cipher.decrypt(encrypted);

        assertThat(encrypted).isNotEqualTo(plaintext);
        assertThat(decrypted).isEqualTo(plaintext);
    }

    @Test
    void producesUniqueCiphertextsForIdenticalPlaintextDueToRandomIv() {
        String plaintext = "identical message";

        String first = cipher.encrypt(plaintext);
        String second = cipher.encrypt(plaintext);

        assertThat(first).isNotEqualTo(second);
        assertThat(cipher.decrypt(first)).isEqualTo(plaintext);
        assertThat(cipher.decrypt(second)).isEqualTo(plaintext);
    }

    @Test
    void failsDecryptionWhenPayloadIsTampered() {
        String encrypted = cipher.encrypt("tamper-proof test");
        byte[] payload = Base64.getDecoder().decode(encrypted);
        payload[payload.length - 1] ^= 0x01;
        String tampered = Base64.getEncoder().encodeToString(payload);

        assertThatThrownBy(() -> cipher.decrypt(tampered))
                .isInstanceOf(MessageCryptoException.class)
                .hasMessage("Message decryption failed");
    }

    @Test
    void failsDecryptionWhenUsingADifferentKey() {
        AesGcmMessageCipher otherCipher = new AesGcmMessageCipher(
                new SecretKeySpec("different_key_16".getBytes(StandardCharsets.UTF_8), "AES")
        );

        String encrypted = cipher.encrypt("private message");

        assertThatThrownBy(() -> otherCipher.decrypt(encrypted))
                .isInstanceOf(MessageCryptoException.class)
                .hasMessage("Message decryption failed");
    }

    @Test
    void failsWhenCiphertextIsTooShortOrInvalidBase64() {
        assertThatThrownBy(() -> cipher.decrypt("not-base64!"))
                .isInstanceOf(MessageCryptoException.class);

        String shortPayload = Base64.getEncoder().encodeToString(new byte[10]);
        assertThatThrownBy(() -> cipher.decrypt(shortPayload))
                .isInstanceOf(MessageCryptoException.class);
    }
}
