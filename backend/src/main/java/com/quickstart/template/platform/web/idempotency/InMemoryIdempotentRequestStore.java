package com.quickstart.template.platform.web.idempotency;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class InMemoryIdempotentRequestStore implements IdempotentRequestStore {

    private static final Logger log = LoggerFactory.getLogger(InMemoryIdempotentRequestStore.class);

    private final ConcurrentHashMap<String, Entry> entries = new ConcurrentHashMap<>();
    private final int capacity;
    private final long defaultTtlMillis;
    private ScheduledExecutorService sweeper;

    public InMemoryIdempotentRequestStore(
            @Value("${app.idempotency.in-memory.capacity:10000}") int capacity,
            @Value("${app.idempotency.default-ttl-seconds:300}") long defaultTtlSeconds
    ) {
        this.capacity = Math.max(100, capacity);
        this.defaultTtlMillis = Math.max(1_000, defaultTtlSeconds * 1_000);
    }

    @PostConstruct
    void start() {
        sweeper = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "idempotency-sweeper");
            t.setDaemon(true);
            return t;
        });
        sweeper.scheduleAtFixedRate(this::sweep, 30, 30, TimeUnit.SECONDS);
    }

    @PreDestroy
    void stop() {
        if (sweeper != null) {
            sweeper.shutdownNow();
        }
    }

    @Override
    public Optional<StoredResponse> lookup(String key) {
        if (key == null || key.isEmpty()) {
            return Optional.empty();
        }
        Entry entry = entries.get(key);
        if (entry == null) {
            return Optional.empty();
        }
        if (entry.isExpired()) {
            entries.remove(key, entry);
            return Optional.empty();
        }
        return Optional.of(entry.response);
    }

    @Override
    public void store(String key, StoredResponse response, Duration ttl) {
        if (key == null || key.isEmpty() || response == null) {
            return;
        }
        long ttlMillis = (ttl == null || ttl.isZero() || ttl.isNegative())
                ? defaultTtlMillis : ttl.toMillis();
        Entry entry = new Entry(response, System.currentTimeMillis() + ttlMillis);
        entries.put(key, entry);
        if (entries.size() > capacity) {
            evictOldest();
        }
    }

    private void evictOldest() {
        entries.entrySet().stream()
                .min((a, b) -> Long.compare(a.getValue().expiresAtMillis, b.getValue().expiresAtMillis))
                .ifPresent(oldest -> entries.remove(oldest.getKey(), oldest.getValue()));
    }

    private void sweep() {
        try {
            long now = System.currentTimeMillis();
            entries.entrySet().removeIf(e -> e.getValue().expiresAtMillis <= now);
        } catch (Exception e) {
            log.warn("idempotency sweep failed: {}", e.getMessage());
        }
    }

    int size() {
        return entries.size();
    }

    private static final class Entry {
        final StoredResponse response;
        final long expiresAtMillis;

        Entry(StoredResponse response, long expiresAtMillis) {
            this.response = response;
            this.expiresAtMillis = expiresAtMillis;
        }

        boolean isExpired() {
            return expiresAtMillis <= System.currentTimeMillis();
        }
    }

    public static StoredResponse capturedNow(int status, java.util.Map<String, java.util.List<String>> headers,
                                             byte[] body, String contentType) {
        return new StoredResponse(status, headers, body, contentType, Instant.now());
    }
}
