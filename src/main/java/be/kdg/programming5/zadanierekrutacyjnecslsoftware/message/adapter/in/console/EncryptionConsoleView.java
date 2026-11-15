package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.adapter.in.console;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.adapter.out.crypto.MessageCipher;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.exception.MessageCryptoException;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.Scanner;

public class EncryptionConsoleView {

    private final MessageCipher messageCipher;
    private final Scanner scanner;
    private final PrintStream out;

    public EncryptionConsoleView(MessageCipher messageCipher) {
        this(messageCipher, System.in, System.out);
    }

    public EncryptionConsoleView(MessageCipher messageCipher, InputStream in, PrintStream out) {
        this.messageCipher = messageCipher;
        this.scanner = new Scanner(in);
        this.out = out;
    }

    public void run() {
        out.println("=== AES-128-GCM console demonstration ===");
        out.println("Enter 0 to quit.");

        while (true) {
            out.println();
            out.println("1 - Encrypt message");
            out.println("2 - Decrypt message");
            out.println("0 - Exit");
            out.print("Choice: ");

            String choice = readLine();
            if (choice == null || "0".equals(choice)) {
                break;
            }

            switch (choice) {
                case "1" -> handleEncrypt();
                case "2" -> handleDecrypt();
                default -> out.println("Unknown option. Enter 1, 2, or 0.");
            }
        }

        out.println("Console demonstration closed.");
    }

    private void handleEncrypt() {
        out.print("Message to encrypt (0 to return): ");
        String message = readLine();
        if (message == null || "0".equals(message)) {
            return;
        }

        try {
            String encryptedMessage = messageCipher.encrypt(message);
            out.println("Encrypted: " + encryptedMessage);
        } catch (MessageCryptoException exception) {
            out.println("Unable to encrypt the message: " + exception.getMessage());
        }
    }

    private void handleDecrypt() {
        out.print("Base64-encoded encrypted message (0 to return): ");
        String encryptedMessage = readLine();
        if (encryptedMessage == null || "0".equals(encryptedMessage)) {
            return;
        }

        try {
            String decrypted = messageCipher.decrypt(encryptedMessage);
            out.println("Decrypted: " + decrypted);
        } catch (MessageCryptoException exception) {
            out.println("Unable to decrypt the message. Check the value and key.");
        }
    }

    private String readLine() {
        if (!scanner.hasNextLine()) {
            return null;
        }
        return scanner.nextLine().trim();
    }
}
