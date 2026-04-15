package com.quickstart.template.contexts.entitlement.application;

import com.quickstart.template.contexts.entitlement.api.dto.EntitlementStatusDTO;

public class EntitlementBlockedException extends RuntimeException {
    private final String blockingReason;
    private final EntitlementStatusDTO status;

    public EntitlementBlockedException(String message, String blockingReason, EntitlementStatusDTO status) {
        super(message);
        this.blockingReason = blockingReason;
        this.status = status;
    }

    public String getBlockingReason() {
        return blockingReason;
    }

    public EntitlementStatusDTO getStatus() {
        return status;
    }
}
