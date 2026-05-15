package com.quickstart.template.platform.web.sse;

import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class SseStreamWriter {

    public static final String EVENT_DONE = "done";
    public static final String EVENT_ERROR = "error";
    public static final String EVENT_HEARTBEAT = "heartbeat";

    private static final Logger log = LoggerFactory.getLogger(SseStreamWriter.class);
    private static final ScheduledExecutorService HEARTBEAT_POOL =
            Executors.newScheduledThreadPool(2, r -> {
                Thread t = new Thread(r, "sse-heartbeat");
                t.setDaemon(true);
                return t;
            });

    private final SseEmitter emitter;
    private final AtomicBoolean closed = new AtomicBoolean(false);
    private volatile ScheduledFuture<?> heartbeatTask;

    private SseStreamWriter(SseEmitter emitter) {
        this.emitter = emitter;
        this.emitter.onCompletion(() -> {
            closed.set(true);
            cancelHeartbeat();
        });
        this.emitter.onTimeout(() -> {
            closed.set(true);
            cancelHeartbeat();
        });
        this.emitter.onError(t -> {
            closed.set(true);
            cancelHeartbeat();
        });
    }

    public static SseStreamWriter open(HttpServletResponse response, long timeoutMillis) {
        if (response != null) {
            response.setHeader("X-Accel-Buffering", "no");
            response.setHeader("Cache-Control", "no-cache");
            response.setHeader("Connection", "keep-alive");
        }
        return new SseStreamWriter(new SseEmitter(timeoutMillis));
    }

    public SseEmitter emitter() {
        return emitter;
    }

    public boolean isClosed() {
        return closed.get();
    }

    public void event(String name, Object data) {
        if (closed.get()) {
            return;
        }
        try {
            emitter.send(SseEmitter.event().name(name).data(data, MediaType.APPLICATION_JSON));
        } catch (IOException e) {
            log.debug("SSE send failed (event={}): {}", name, e.getMessage());
            closeQuietly();
        } catch (IllegalStateException e) {
            closeQuietly();
        }
    }

    public void error(String message) {
        if (closed.get()) {
            return;
        }
        try {
            emitter.send(SseEmitter.event().name(EVENT_ERROR)
                    .data(java.util.Map.of("message", message), MediaType.APPLICATION_JSON));
        } catch (IOException | IllegalStateException ignored) {
        }
    }

    public void heartbeat() {
        if (closed.get()) {
            return;
        }
        try {
            emitter.send(SseEmitter.event().name(EVENT_HEARTBEAT).comment("keepalive"));
        } catch (IOException | IllegalStateException ignored) {
            closeQuietly();
        }
    }

    public void scheduleHeartbeat(long intervalSeconds) {
        if (closed.get() || intervalSeconds <= 0) {
            return;
        }
        cancelHeartbeat();
        heartbeatTask = HEARTBEAT_POOL.scheduleAtFixedRate(
                this::heartbeat, intervalSeconds, intervalSeconds, TimeUnit.SECONDS);
    }

    public void complete() {
        if (closed.compareAndSet(false, true)) {
            cancelHeartbeat();
            try {
                emitter.send(SseEmitter.event().name(EVENT_DONE)
                        .data(java.util.Map.of("status", "done"), MediaType.APPLICATION_JSON));
            } catch (IOException | IllegalStateException ignored) {
            }
            try {
                emitter.complete();
            } catch (IllegalStateException ignored) {
            }
        }
    }

    public void completeWithError(Throwable throwable) {
        if (closed.compareAndSet(false, true)) {
            cancelHeartbeat();
            error(throwable.getMessage() == null ? throwable.getClass().getSimpleName() : throwable.getMessage());
            try {
                emitter.completeWithError(throwable);
            } catch (IllegalStateException ignored) {
            }
        }
    }

    private void closeQuietly() {
        if (closed.compareAndSet(false, true)) {
            cancelHeartbeat();
            try {
                emitter.complete();
            } catch (IllegalStateException ignored) {
            }
        }
    }

    private void cancelHeartbeat() {
        ScheduledFuture<?> task = heartbeatTask;
        if (task != null) {
            task.cancel(false);
            heartbeatTask = null;
        }
    }
}
