package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.business;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.crypto.AesGcmMessageCipher;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.crypto.MessageCipher;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.exception.MessageCryptoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Arrays;
import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AesGcmMessageCipherTest {

    private MessageCipher messageCipher;

    @BeforeEach
    void setUp() {
        messageCipher = new AesGcmMessageCipher(keyFilledWith((byte) 1));
    }

    @Test
    void encryptsAndDecryptsUnicodeText() {
        String plaintext = "Poufna wiadomość: To jest wiadomość testowa.";

        String encryptedMessage = messageCipher.encrypt(plaintext);

        assertThat(encryptedMessage).isNotEqualTo(plaintext);
        assertThat(messageCipher.decrypt(encryptedMessage)).isEqualTo(plaintext);
    }

    @Test
    void encryptsTheSameTextDifferentlyEachTime() {
        String first = messageCipher.encrypt("same message");
        String second = messageCipher.encrypt("same message");

        assertThat(first).isNotEqualTo(second);
        assertThat(messageCipher.decrypt(first)).isEqualTo("same message");
        assertThat(messageCipher.decrypt(second)).isEqualTo("same message");
    }

    @Test
    void rejectsModifiedCiphertext() {
        byte[] modified = Base64.getDecoder().decode(messageCipher.encrypt("message"));
        modified[modified.length - 1] ^= 1;

        assertThatThrownBy(() -> messageCipher.decrypt(Base64.getEncoder().encodeToString(modified)))
                .isInstanceOf(MessageCryptoException.class)
                .hasMessage("Message decryption failed");
    }

    @Test
    void rejectsInvalidBase64() {
        assertThatThrownBy(() -> messageCipher.decrypt("not valid Base64!"))
                .isInstanceOf(MessageCryptoException.class)
                .hasMessage("Message decryption failed");
    }

    @Test
    void rejectsAnEncryptedMessageThatIsTooShort() {
        String tooShort = Base64.getEncoder().encodeToString(new byte[12]);

        assertThatThrownBy(() -> messageCipher.decrypt(tooShort))
                .isInstanceOf(MessageCryptoException.class)
                .hasMessage("Message decryption failed");
    }

    @Test
    void rejectsDecryptionWithADifferentKey() {
        String encryptedMessage = messageCipher.encrypt("message");
        MessageCipher differentCipher = new AesGcmMessageCipher(keyFilledWith((byte) 2));

        assertThatThrownBy(() -> differentCipher.decrypt(encryptedMessage))
                .isInstanceOf(MessageCryptoException.class);
    }

    @Test
    void requiresA128BitAesKey() {
        SecretKey shortKey = new SecretKeySpec(new byte[8], "AES");
        SecretKey longKey = new SecretKeySpec(new byte[32], "AES");
        SecretKey wrongAlgorithm = new SecretKeySpec(new byte[16], "ChaCha20");

        assertThatThrownBy(() -> new AesGcmMessageCipher(shortKey))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new AesGcmMessageCipher(longKey))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new AesGcmMessageCipher(wrongAlgorithm))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private static SecretKey keyFilledWith(byte value) {
        byte[] keyBytes = new byte[16];
        Arrays.fill(keyBytes, value);
        return new SecretKeySpec(keyBytes, "AES");
    }
}
