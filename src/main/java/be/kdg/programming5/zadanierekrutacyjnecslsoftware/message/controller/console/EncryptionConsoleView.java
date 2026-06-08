package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.console;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.business.MessageCipher;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.exception.MessageCryptoException;

import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.Scanner;

/**
 * Demo presentation layer. Cryptographic failures are deliberately reduced to
 * a generic message so key/tag details are not disclosed.
 */
public class EncryptionConsoleView {

    private static final String EXIT_VALUE = "0";
    private static final String ENCRYPT_OPTION = "1";
    private static final String DECRYPT_OPTION = "2";

    private final MessageCipher messageCipher;
    private final Scanner input;
    private final PrintStream output;

    /**
     * Uses process standard input and output; tests use the package-private
     * constructor to avoid global streams.
     */
    public EncryptionConsoleView(MessageCipher messageCipher) {
        this(messageCipher, System.in, System.out);
    }

    EncryptionConsoleView(MessageCipher messageCipher, InputStream input, PrintStream output) {
        this.messageCipher = Objects.requireNonNull(messageCipher, "messageCipher must not be null");
        this.input = new Scanner(
                Objects.requireNonNull(input, "input must not be null"),
                StandardCharsets.UTF_8
        );
        this.output = Objects.requireNonNull(output, "output must not be null");
    }

    /**
     * Terminates on {@code 0} at either prompt or when standard input closes.
     */
    public void run() {
        printHeader();

        while (true) {
            String operation = readLine("Choose: [1] encrypt, [2] decrypt, [0] exit: ");
            if (operation == null || EXIT_VALUE.equals(operation)) {
                output.println("Console demonstration closed.");
                return;
            }

            if (ENCRYPT_OPTION.equals(operation)) {
                if (!encryptMessage()) {
                    return;
                }
            } else if (DECRYPT_OPTION.equals(operation)) {
                if (!decryptMessage()) {
                    return;
                }
            } else {
                output.println("Unknown option. Enter 1, 2, or 0.");
            }
        }
    }

    private void printHeader() {
        output.println("AES-128-GCM console demonstration");
        output.println("--------------------------------");
        output.println("The temporary key is kept in memory and is not printed.");
    }

    private boolean encryptMessage() {
        String plaintext = readLine("Enter plaintext (0 exits): ");
        if (plaintext == null || EXIT_VALUE.equals(plaintext)) {
            output.println("Console demonstration closed.");
            return false;
        }

        output.println("Encrypted: " + messageCipher.encrypt(plaintext));
        return true;
    }

    private boolean decryptMessage() {
        String encryptedMessage = readLine("Enter Base64 encrypted message (0 exits): ");
        if (encryptedMessage == null || EXIT_VALUE.equals(encryptedMessage)) {
            output.println("Console demonstration closed.");
            return false;
        }

        try {
            output.println("Decrypted: " + messageCipher.decrypt(encryptedMessage));
        } catch (MessageCryptoException exception) {
            output.println("Unable to decrypt the message. Check the value and key.");
        }
        return true;
    }

    private String readLine(String prompt) {
        output.print(prompt);
        output.flush();
        return input.hasNextLine() ? input.nextLine() : null;
    }
}
