package be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.crypto;

import be.kdg.programming5.zadanierekrutacyjnecslsoftware.message.ports.out.CipherEnginePort;

/**
 * Boundary for reversible message encryption.
 * Extends the outbound {@link CipherEnginePort} for hexagonal architecture alignment.
 */
public interface MessageCipher extends CipherEnginePort {
}
