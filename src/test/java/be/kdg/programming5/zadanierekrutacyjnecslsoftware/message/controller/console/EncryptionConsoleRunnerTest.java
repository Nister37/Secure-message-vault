package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.controller.console;

import org.junit.jupiter.api.Test;
import org.springframework.boot.DefaultApplicationArguments;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class EncryptionConsoleRunnerTest {

    private final EncryptionConsoleView consoleView = mock(EncryptionConsoleView.class);
    private final EncryptionConsoleRunner runner = new EncryptionConsoleRunner(consoleView);

    @Test
    void startsTheInteractiveConsoleView() {
        runner.run(new DefaultApplicationArguments());

        verify(consoleView).run();
    }
}
