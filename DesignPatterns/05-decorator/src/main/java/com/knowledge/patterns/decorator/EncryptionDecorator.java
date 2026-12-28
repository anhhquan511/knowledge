package com.knowledge.patterns.decorator;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Minh họa Decorator mã hóa/giải mã (dùng XOR đơn giản cho mục đích học tập,
 * trong production cần dùng AES-GCM từ javax.crypto).
 */
public class EncryptionDecorator extends DataSourceDecorator {

    private final byte secretKey;

    public EncryptionDecorator(DataSource wrappee, byte secretKey) {
        super(wrappee);
        this.secretKey = secretKey;
    }

    public EncryptionDecorator(DataSource wrappee) {
        this(wrappee, (byte) 0x5A);
    }

    @Override
    public void writeData(String data) {
        super.writeData(encode(data));
    }

    @Override
    public String readData() {
        return decode(super.readData());
    }

    private String encode(String plainText) {
        byte[] bytes = plainText.getBytes(StandardCharsets.UTF_8);
        for (int i = 0; i < bytes.length; i++) {
            bytes[i] = (byte) (bytes[i] ^ secretKey);
        }
        return Base64.getEncoder().encodeToString(bytes);
    }

    private String decode(String encoded) {
        byte[] bytes = Base64.getDecoder().decode(encoded);
        for (int i = 0; i < bytes.length; i++) {
            bytes[i] = (byte) (bytes[i] ^ secretKey);
        }
        return new String(bytes, StandardCharsets.UTF_8);
    }
}
