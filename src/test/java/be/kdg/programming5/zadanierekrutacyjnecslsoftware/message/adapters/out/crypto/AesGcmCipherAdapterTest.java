package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.adapters.out.crypto;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.crypto.MessageCipher;
import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.exception.MessageCryptoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AesGcmCipherAdapterTest {

    private MessageCipher cipher;
    private AesGcmCipherAdapter adapter;

    @BeforeEach
    void setUp() {
        cipher = mock(MessageCipher.class);
        adapter = new AesGcmCipherAdapter(cipher);
    }

    @Test
    void delegatesEncryptToCipher() {
        when(cipher.encrypt("plaintext")).thenReturn("ciphertext");

        String result = adapter.encrypt("plaintext");

        assertThat(result).isEqualTo("ciphertext");
        verify(cipher).encrypt("plaintext");
    }

    @Test
    void delegatesDecryptToCipher() {
        when(cipher.decrypt("ciphertext")).thenReturn("plaintext");

        String result = adapter.decrypt("ciphertext");

        assertThat(result).isEqualTo("plaintext");
        verify(cipher).decrypt("ciphertext");
    }

    @Test
    void translatesUnexpectedExceptionsToMessageCryptoException() {
        when(cipher.decrypt("bad")).thenThrow(new RuntimeException("unexpected crypto failure"));

        assertThatThrownBy(() -> adapter.decrypt("bad"))
                .isInstanceOf(MessageCryptoException.class)
                .hasMessage("Message decryption failed");
    }
}
