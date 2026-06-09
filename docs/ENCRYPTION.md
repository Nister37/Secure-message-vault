# AES-128-GCM Message Encryption

## Security contract

The implementation provides:

- reversible message encryption with AES-128;
- modification detection through GCM authentication;
- a fresh random IV for every encryption;
- one Base64 value suitable for JSON and PostgreSQL text storage.

It does not provide:

- password storage; passwords use bcrypt;
- authorization; repositories must enforce message ownership;
- key rotation; replacing the single configured key makes old messages
  unreadable.

The encoded format is part of the application contract:

```text
Base64(12-byte IV + ciphertext + 16-byte GCM tag)
```

Changing this layout requires a data migration or format versioning.

## Why GCM?

AES encrypts fixed-size blocks. GCM, or Galois/Counter Mode, defines how AES
encrypts a complete message and adds an authentication tag.

```mermaid
flowchart LR
    Plaintext["Plaintext"]
    Key["Secret AES key"]
    IV["Unique IV"]
    GCM["AES-GCM"]
    Ciphertext["Ciphertext"]
    Tag["Authentication tag"]

    Plaintext --> GCM
    Key --> GCM
    IV --> GCM
    GCM --> Ciphertext
    GCM --> Tag
```

The tag makes decryption fail when the key, IV, ciphertext, or tag is wrong.
This protects both confidentiality and integrity.

GCM is preferable here because:

- ECB leaks patterns and provides no authentication;
- CBC needs a separate, correctly combined authentication mechanism;
- GCM encrypts and authenticates in one operation.

## Java cryptography objects

```mermaid
flowchart LR
    Config["Configuration"]
    Key["SecretKey"]
    Random["SecureRandom"]
    Params["GCMParameterSpec"]
    Cipher["Cipher"]
    Encoded["Base64 message"]

    Config -->|"supplies 128-bit AES key"| Key
    Random -->|"generates IV"| Params
    Key --> Cipher
    Params --> Cipher
    Cipher --> Encoded
```

| Object | Purpose | Important constraint |
| --- | --- | --- |
| `SecretKey` | Holds the symmetric AES key used for encryption and decryption. | Must be AES and exactly 128 bits. Never log or store it with ciphertext. |
| `SecureRandom` | Generates unpredictable IV values. | `Random` and `Math.random()` are not suitable for cryptography. |
| `GCMParameterSpec` | Supplies the IV and authentication-tag size to GCM. | Decryption must use the IV stored with that encrypted message. |
| `Cipher` | Performs one encryption or decryption operation. | It is stateful and not thread-safe, so each operation creates a new instance. |

`Cipher.getInstance("AES/GCM/NoPadding")` selects authenticated AES-GCM. Using
only `"AES"` may select ECB mode.

## Initialization vector

IV means **Initialization Vector**. It gives each encryption operation a unique
starting state.

The IV:

- is 12 bytes, the standard GCM length;
- is generated separately for every encryption;
- is stored openly before the ciphertext;
- is required during decryption;
- is not a key and does not need to be secret.

```text
"hello" + IV A -> encrypted value A
"hello" + IV B -> encrypted value B
```

Reusing an IV with the same GCM key can compromise confidentiality and
authentication. `SecureRandom` makes accidental reuse extremely unlikely.

## Constants

| Constant | Meaning | Why it exists |
| --- | --- | --- |
| `AES_KEY_LENGTH_BYTES = 16` | AES-128 key length. | Rejects accidental use of an unexpected key size. |
| `IV_LENGTH_BYTES = 12` | GCM IV length. | Defines where the IV ends when decoding the stored format. |
| `AUTHENTICATION_TAG_BYTES = 16` | GCM tag length in bytes. | Establishes the minimum valid encoded payload length. |
| `AUTHENTICATION_TAG_BITS = 128` | The same tag length in bits. | `GCMParameterSpec` requires bits rather than bytes. |
| `TRANSFORMATION = "AES/GCM/NoPadding"` | Java cipher selection. | Prevents provider-dependent defaults and explicitly requests authenticated encryption. |

The AES key and GCM tag are both 128 bits, but they serve different purposes:
the key controls access; the tag detects invalid or modified data.

## Stored format

```mermaid
flowchart LR
    IV["IV<br/>12 bytes"]
    Text["Ciphertext<br/>variable length"]
    Tag["GCM tag<br/>16 bytes"]

    IV --- Text --- Tag
```

Java appends the tag to the ciphertext returned by `Cipher.doFinal`. The
implementation prepends the IV and Base64-encodes the combined bytes.

Base64 is transport encoding, not encryption.

## Method behavior

### Constructor

The constructor rejects keys that are not AES-128. Validation happens once so
later operations cannot silently use an incompatible key.

```mermaid
flowchart TD
    Start["Receive SecretKey"] --> AES{"AES algorithm?"}
    AES -- No --> Reject["Reject configuration"]
    AES -- Yes --> Length{"Exactly 128 bits?"}
    Length -- No --> Reject
    Length -- Yes --> Store["Store key"]
```

### `encrypt`

```mermaid
sequenceDiagram
    actor Caller
    participant Service as AesGcmMessageCipher
    participant Random as SecureRandom
    participant Cipher as Cipher

    Caller->>Service: plaintext
    Service->>Random: create fresh 12-byte IV
    Service->>Cipher: initialize ENCRYPT_MODE with key and IV
    Service->>Cipher: doFinal(UTF-8 plaintext)
    Cipher-->>Service: ciphertext + tag
    Service->>Service: prepend IV and Base64-encode
    Service-->>Caller: encoded encrypted message
```

The fresh IV is the critical invariant: identical plaintext encrypted twice
must produce different encoded values.

### `decrypt`

```mermaid
sequenceDiagram
    actor Caller
    participant Service as AesGcmMessageCipher
    participant Cipher as Cipher

    Caller->>Service: Base64 message
    Service->>Service: decode and validate minimum length
    Service->>Service: split IV from ciphertext + tag
    Service->>Cipher: initialize DECRYPT_MODE with key and IV
    Service->>Cipher: doFinal(ciphertext + tag)
    alt Authentication succeeds
        Cipher-->>Service: UTF-8 plaintext
        Service-->>Caller: original message
    else Wrong key or modified/malformed data
        Cipher-->>Service: security failure
        Service-->>Caller: MessageCryptoException
    end
```

GCM verifies the tag inside `doFinal`; the application does not compare tags
itself.

### Helpers

- `initializedCipher` centralizes identical GCM setup and always returns a fresh
  stateful `Cipher`.
- `validateKey` enforces the algorithm and key-size invariant at startup.
- `validateEncryptedMessageLength` rejects values shorter than the minimum
  `12-byte IV + 16-byte tag`. Empty plaintext is valid, so 28 bytes is the true
  minimum decoded size.

## Failure handling

Malformed Base64, invalid length, wrong keys, modified ciphertext, and invalid
tags are exposed uniformly as `MessageCryptoException`.

The HTTP layer should map this to a generic error. It must not reveal whether
the key, IV, tag, or ciphertext was wrong.

## Authorization

Encryption does not establish ownership. Database access must include the
authenticated owner in the query. The current service does this in two places:

```java
existsByOwnerIdAndEncryptedMessage(ownerId, encryptedMessage)
findByOwnerIdOrderByCreatedAtDescIdDesc(ownerId, pageable)
```

Decryption checks ownership before calling the cipher. History is also filtered
by owner id, so one user cannot list or decrypt another user's stored values.

## Interactive console

The `console-demo` profile generates an in-memory key for one process and starts
an encrypt/decrypt loop:

```bash
./gradlew bootRun --args='--spring.profiles.active=console-demo'
```

Use `1` to encrypt, `2` to decrypt, and `0` to exit. Entering `0` at a message
prompt also exits. Invalid ciphertext reports a generic error and returns to the
menu.

Because the demo key disappears when the process exits, ciphertext from one run
cannot be decrypted in a later run. This profile must not be used for persisted
messages.
