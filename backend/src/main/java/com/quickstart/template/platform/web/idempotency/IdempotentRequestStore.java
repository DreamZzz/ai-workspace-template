package com.quickstart.template.platform.web.idempotency;

import java.time.Duration;
import java.util.Optional;

public interface IdempotentRequestStore {

    Optional<StoredResponse> lookup(String key);

    void store(String key, StoredResponse response, Duration ttl);
}
