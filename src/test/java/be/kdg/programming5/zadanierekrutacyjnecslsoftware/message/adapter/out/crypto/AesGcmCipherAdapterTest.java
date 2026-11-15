package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.adapter.out.crypto;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.exception.MessageCryptoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AesGcmCipherAdapterTest {

    private MessageCipher messageCipher;
    private AesGcmCipherAdapter adapter;

    @BeforeEach
    void setUp() {
        messageCipher = mock(MessageCipher.class);
        adapter = new AesGcmCipherAdapter(messageCipher);
    }

    @Test
    void delegatesEncryptToUnderlyingCipher() {
        when(messageCipher.encrypt("plaintext")).thenReturn("ciphertext");

        String result = adapter.encrypt("plaintext");

        assertThat(result).isEqualTo("ciphertext");
        verify(messageCipher).encrypt("plaintext");
    }

    @Test
    void delegatesDecryptToUnderlyingCipher() {
        when(messageCipher.decrypt("ciphertext")).thenReturn("plaintext");

        String result = adapter.decrypt("ciphertext");

        assertThat(result).isEqualTo("plaintext");
        verify(messageCipher).decrypt("ciphertext");
    }

    @Test
    void propagatesDomainCryptoExceptionDirectly() {
        MessageCryptoException domainException = new MessageCryptoException("decryption failed");
        when(messageCipher.decrypt("bad-cipher")).thenThrow(domainException);

        assertThatThrownBy(() -> adapter.decrypt("bad-cipher"))
                .isSameAs(domainException);
    }

    @Test
    void wrapsUnexpectedExceptionsInDomainCryptoException() {
        when(messageCipher.encrypt("text")).thenThrow(new RuntimeException("unexpected lower level failure"));

        assertThatThrownBy(() -> adapter.encrypt("text"))
                .isInstanceOf(MessageCryptoException.class)
                .hasMessage("Message encryption failed");
    }
}
