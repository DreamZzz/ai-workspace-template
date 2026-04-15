package com.quickstart.template.contexts.entitlement.application;

import com.quickstart.template.contexts.entitlement.api.dto.EntitlementStatusDTO;

public record EntitlementConsumptionResult(
        boolean allowed,
        String blockingReason,
        EntitlementStatusDTO status,
        boolean consumedCredit
) {
    public static EntitlementConsumptionResult allowed(EntitlementStatusDTO status, boolean consumedCredit) {
        return new EntitlementConsumptionResult(true, null, status, consumedCredit);
    }

    public static EntitlementConsumptionResult blocked(String blockingReason, EntitlementStatusDTO status) {
        return new EntitlementConsumptionResult(false, blockingReason, status, false);
    }
}
