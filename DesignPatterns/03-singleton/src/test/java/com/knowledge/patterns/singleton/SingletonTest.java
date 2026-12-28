package com.knowledge.patterns.singleton;

import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class SingletonTest {

    @Test
    void shouldReturnExactSameInstance() {
        AppConfigManager first = AppConfigManager.getInstance();
        AppConfigManager second = AppConfigManager.getInstance();

        assertSame(first, second);

        first.set("test.key", "42");
        assertEquals("42", second.get("test.key"));
    }

    @Test
    void shouldBeThreadSafeAcrossConcurrentThreads() throws InterruptedException {
        int threadCount = 16;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch readyLatch = new CountDownLatch(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        Set<Integer> identityHashes = ConcurrentHashMap.newKeySet();

        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                readyLatch.countDown();
                try {
                    startLatch.await();
                    AppConfigManager instance = AppConfigManager.getInstance();
                    identityHashes.add(System.identityHashCode(instance));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        assertTrue(readyLatch.await(5, TimeUnit.SECONDS));
        startLatch.countDown();
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS));
        executor.shutdown();

        assertEquals(1, identityHashes.size(), "All threads must observe the exact same Singleton instance");
    }

    @Test
    void shouldSupportEnumSingleton() {
        EnumConfigRegistry first = EnumConfigRegistry.INSTANCE;
        EnumConfigRegistry second = EnumConfigRegistry.INSTANCE;

        assertSame(first, second);
        first.setFeature("newCheckout", true);
        assertTrue(second.isFeatureEnabled("newCheckout"));
    }
}
