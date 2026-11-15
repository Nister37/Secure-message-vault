package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.adapter.in.console;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.adapter.out.crypto.AesGcmMessageCipher;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.adapter.out.crypto.MessageCipher;
import org.junit.jupiter.api.Test;

import javax.crypto.spec.SecretKeySpec;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class EncryptionConsoleViewTest {

    private final MessageCipher messageCipher =
            new AesGcmMessageCipher(new SecretKeySpec(new byte[16], "AES"));

    @Test
    void encryptsUserInputAndLoopsUntilZero() {
        String output = runConsole("1\nconsole test\n0\n");

        assertThat(output)
                .contains("AES-128-GCM console demonstration")
                .contains("Encrypted: ")
                .contains("Console demonstration closed.")
                .doesNotContain("Decrypted: console test");
    }

    @Test
    void decryptsUserInputAndLoopsUntilZero() {
        String encryptedMessage = messageCipher.encrypt("secret console text");

        String output = runConsole("2\n" + encryptedMessage + "\n0\n");

        assertThat(output)
                .contains("Decrypted: secret console text")
                .contains("Console demonstration closed.");
    }

    @Test
    void exitsWhenZeroIsEnteredAsTheMessage() {
        String output = runConsole("1\n0\n");

        assertThat(output)
                .contains("Console demonstration closed.")
                .doesNotContain("Encrypted:");
    }

    @Test
    void reportsInvalidEncryptedInputAndKeepsRunning() {
        String output = runConsole("2\ninvalid Base64!\n0\n");

        assertThat(output)
                .contains("Unable to decrypt the message. Check the value and key.")
                .contains("Console demonstration closed.");
    }

    @Test
    void reportsUnknownOptionsAndKeepsRunning() {
        String output = runConsole("9\n0\n");

        assertThat(output)
                .contains("Unknown option. Enter 1, 2, or 0.")
                .contains("Console demonstration closed.");
    }

    private String runConsole(String commands) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        EncryptionConsoleView view = new EncryptionConsoleView(
                messageCipher,
                new ByteArrayInputStream(commands.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(buffer, true, StandardCharsets.UTF_8)
        );

        view.run();

        return buffer.toString(StandardCharsets.UTF_8);
    }
}
