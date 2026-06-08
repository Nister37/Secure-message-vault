package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.config;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.business.MessageCipher;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.exception.CryptoConfigurationException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EncryptionConfigurationTest {

    private final EncryptionConfiguration configuration = new EncryptionConfiguration();

    @Test
    void createsCipherFromBase64Encoded128BitKey() {
        MessageCipher cipher = configuration.messageCipher("AAECAwQFBgcICQoLDA0ODw==");

        String encrypted = cipher.encrypt("configured key");

        assertThat(cipher.decrypt(encrypted)).isEqualTo("configured key");
    }

    @Test
    void rejectsMissingMalformedAndIncorrectLengthKeys() {
        assertThatThrownBy(() -> configuration.messageCipher(""))
                .isInstanceOf(CryptoConfigurationException.class);
        assertThatThrownBy(() -> configuration.messageCipher("not Base64!"))
                .isInstanceOf(CryptoConfigurationException.class);
        assertThatThrownBy(() -> configuration.messageCipher("AAECAwQFBgc="))
                .isInstanceOf(CryptoConfigurationException.class);
    }
}
