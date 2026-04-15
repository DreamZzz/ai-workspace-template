package com.quickstart.template.contexts.integration.application.status;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class EntitlementBillingIntegrationContributor extends AbstractIntegrationCapabilityContributor {
    private final int freeDailyQuota;
    private final int initialCredits;

    public EntitlementBillingIntegrationContributor(
            @Value("${app.entitlement.free-daily-quota:10}") int freeDailyQuota,
            @Value("${app.entitlement.initial-credit-balance:0}") int initialCredits
    ) {
        this.freeDailyQuota = freeDailyQuota;
        this.initialCredits = initialCredits;
    }

    @Override
    public int getOrder() {
        return 46;
    }

    @Override
    public com.quickstart.template.contexts.integration.application.IntegrationStatusDescriptor describe() {
        return descriptor(
                "entitlement-billing",
                "builtin",
                "workspace-quota",
                freeDailyQuota >= 0 && initialCredits >= 0,
                true,
                "当前运行额度采用 workspace 级免费日额度 + credits 语义。"
        );
    }
}
