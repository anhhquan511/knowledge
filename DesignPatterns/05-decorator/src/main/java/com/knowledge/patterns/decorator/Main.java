package com.knowledge.patterns.decorator;

public class Main {
    public static void main(String[] args) {
        String sensitiveReport = "Salary Report 2026: Alice=5000, Bob=4500, Charlie=4800";

        InMemoryDataSource rawStorage = new InMemoryDataSource();
        LoggingDecorator pipeline = new LoggingDecorator(
                new CompressionDecorator(
                        new EncryptionDecorator(rawStorage)
                )
        );

        pipeline.writeData(sensitiveReport);

        System.out.println("Stored raw (compressed + encrypted): " + rawStorage.readData());
        System.out.println("Decoded back via pipeline          : " + pipeline.readData());
        System.out.println("Audit logs                         : " + pipeline.getAuditLogs());
    }
}
