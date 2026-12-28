package com.knowledge.patterns.decorator;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DecoratorTest {

    @Test
    void shouldStackCompressionEncryptionAndLoggingTransparently() {
        String original = "Confidential payload repeated repeated repeated repeated 2026";
        InMemoryDataSource rawStorage = new InMemoryDataSource();
        LoggingDecorator decorated = new LoggingDecorator(
                new CompressionDecorator(
                        new EncryptionDecorator(rawStorage)
                )
        );

        decorated.writeData(original);

        assertNotEquals(original, rawStorage.readData(), "Underlying storage must not contain plaintext");
        assertEquals(original, decorated.readData(), "Reading through decorators must restore exact plaintext");
        assertEquals(2, decorated.getAuditLogs().size());
        assertTrue(decorated.getAuditLogs().get(0).startsWith("WRITE"));
        assertTrue(decorated.getAuditLogs().get(1).startsWith("READ"));
    }

    @Test
    void shouldAllowComposingOnlySubsetOfDecorators() {
        InMemoryDataSource rawStorage = new InMemoryDataSource();
        DataSource encryptedOnly = new EncryptionDecorator(rawStorage);

        encryptedOnly.writeData("SecretToken123");

        assertNotEquals("SecretToken123", rawStorage.readData());
        assertEquals("SecretToken123", encryptedOnly.readData());
    }
}
