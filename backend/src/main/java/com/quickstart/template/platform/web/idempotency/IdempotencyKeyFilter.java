package com.quickstart.template.platform.web.idempotency;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.io.OutputStream;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class IdempotencyKeyFilter extends OncePerRequestFilter {

    public static final String HEADER = "X-Idempotency-Key";
    public static final String REPLAY_HEADER = "X-Idempotency-Replay";

    private static final Logger log = LoggerFactory.getLogger(IdempotencyKeyFilter.class);
    private static final Set<String> WRITE_METHODS = Set.of("POST", "PUT", "PATCH", "DELETE");

    private final IdempotentRequestStore store;
    private final List<String> enabledPrefixes;
    private final long defaultTtlSeconds;

    public IdempotencyKeyFilter(
            IdempotentRequestStore store,
            @Value("${app.idempotency.enabled-paths:/api/v1/runs,/api/v1/sessions,/api/v1/auth/}") String enabledPaths,
            @Value("${app.idempotency.default-ttl-seconds:300}") long defaultTtlSeconds
    ) {
        this.store = store;
        this.enabledPrefixes = Arrays.stream(enabledPaths.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
        this.defaultTtlSeconds = Math.max(1, defaultTtlSeconds);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        if (!WRITE_METHODS.contains(request.getMethod())) {
            return true;
        }
        String path = request.getRequestURI();
        if (path == null) {
            return true;
        }
        boolean matched = enabledPrefixes.stream().anyMatch(path::startsWith);
        if (!matched) {
            return true;
        }
        return !StringUtils.hasText(request.getHeader(HEADER));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String key = request.getHeader(HEADER);

        Optional<StoredResponse> cached = store.lookup(key);
        if (cached.isPresent()) {
            writeFromStore(response, cached.get());
            return;
        }

        ContentCachingResponseWrapper wrapper = new ContentCachingResponseWrapper(response);
        try {
            filterChain.doFilter(request, wrapper);
        } finally {
            byte[] body = wrapper.getContentAsByteArray();
            Map<String, List<String>> headerSnapshot = snapshotHeaders(wrapper);
            StoredResponse stored = new StoredResponse(
                    wrapper.getStatus(),
                    headerSnapshot,
                    body,
                    wrapper.getContentType(),
                    Instant.now()
            );
            try {
                store.store(key, stored, Duration.ofSeconds(defaultTtlSeconds));
            } catch (Exception e) {
                log.warn("Failed to store idempotency entry for key={}: {}", key, e.getMessage());
            }
            wrapper.copyBodyToResponse();
        }
    }

    private Map<String, List<String>> snapshotHeaders(HttpServletResponse response) {
        Map<String, List<String>> headers = new LinkedHashMap<>();
        for (String name : response.getHeaderNames()) {
            Collection<String> values = response.getHeaders(name);
            if (values != null && !values.isEmpty()) {
                headers.put(name, List.copyOf(values));
            }
        }
        return headers;
    }

    private void writeFromStore(HttpServletResponse response, StoredResponse stored) throws IOException {
        response.setStatus(stored.getStatus());
        if (stored.getContentType() != null) {
            response.setContentType(stored.getContentType());
        }
        stored.getHeaders().forEach((name, values) -> {
            for (String value : values) {
                if (!response.containsHeader(name)) {
                    response.setHeader(name, value);
                } else {
                    response.addHeader(name, value);
                }
            }
        });
        response.setHeader(REPLAY_HEADER, "true");
        OutputStream out = response.getOutputStream();
        out.write(stored.getBody());
        out.flush();
    }
}
