package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.adapter.in.console;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.adapter.out.crypto.MessageCipher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Activates the blocking console loop only under the {@code console-demo}
 * profile, keeping normal application startup non-interactive.
 */
@Component
@Profile("console-demo")
public class EncryptionConsoleRunner implements ApplicationRunner {

    private final EncryptionConsoleView consoleView;

    @Autowired
    public EncryptionConsoleRunner(MessageCipher messageCipher) {
        this.consoleView = new EncryptionConsoleView(messageCipher);
    }

    EncryptionConsoleRunner(EncryptionConsoleView consoleView) {
        this.consoleView = consoleView;
    }

    @Override
    public void run(ApplicationArguments args) {
        consoleView.run();
    }
}
