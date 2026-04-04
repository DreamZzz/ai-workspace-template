package com.quickstart.template.contexts.integration.application.status;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class AuthSmsIntegrationContributor extends AbstractIntegrationCapabilityContributor {
    private final String smsProvider;
    private final String smsAccessKeyId;

    public AuthSmsIntegrationContributor(
            @Value("${app.auth.sms.provider:log}") String smsProvider,
            @Value("${app.auth.sms.aliyun.access-key-id:}") String smsAccessKeyId
    ) {
        this.smsProvider = smsProvider;
        this.smsAccessKeyId = smsAccessKeyId;
    }

    @Override
    public int getOrder() {
        return 10;
    }

    @Override
    public com.quickstart.template.contexts.integration.application.IntegrationStatusDescriptor describe() {
        boolean configured = isLogLike(smsProvider) || hasText(smsAccessKeyId);
        boolean healthy = isLogLike(smsProvider) || configured;
        String mode = isLogLike(smsProvider) ? "mock" : "real";
        String guidance = isLogLike(smsProvider)
                ? "当前使用日志模式短信。"
                : (configured ? "当前使用真实短信 provider。" : "如需真实短信，请配置阿里云短信凭据。");
        return descriptor("auth-sms", smsProvider, mode, configured, healthy, guidance);
    }
}
