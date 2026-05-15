package com.quickstart.template.platform.web.idempotency;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class StoredResponse {

    private final int status;
    private final Map<String, List<String>> headers;
    private final byte[] body;
    private final String contentType;
    private final Instant capturedAt;

    public StoredResponse(int status, Map<String, List<String>> headers, byte[] body,
                          String contentType, Instant capturedAt) {
        this.status = status;
        this.headers = headers == null ? Map.of() : Map.copyOf(headers);
        this.body = body == null ? new byte[0] : body;
        this.contentType = contentType;
        this.capturedAt = capturedAt;
    }

    public int getStatus() {
        return status;
    }

    public Map<String, List<String>> getHeaders() {
        return headers;
    }

    public byte[] getBody() {
        return body;
    }

    public String getContentType() {
        return contentType;
    }

    public Instant getCapturedAt() {
        return capturedAt;
    }

    public static Map<String, List<String>> copyHeaders(Map<String, List<String>> source) {
        Map<String, List<String>> copy = new LinkedHashMap<>();
        if (source != null) {
            source.forEach((k, v) -> copy.put(k, List.copyOf(v)));
        }
        return copy;
    }
}
