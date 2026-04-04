package com.quickstart.template.contexts.integration.application.status;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class AuthMailIntegrationContributor extends AbstractIntegrationCapabilityContributor {
    private final String mailProvider;
    private final String smtpHost;

    public AuthMailIntegrationContributor(
            @Value("${app.auth.password-reset.provider:log}") String mailProvider,
            @Value("${spring.mail.host:}") String smtpHost
    ) {
        this.mailProvider = mailProvider;
        this.smtpHost = smtpHost;
    }

    @Override
    public int getOrder() {
        return 20;
    }

    @Override
    public com.quickstart.template.contexts.integration.application.IntegrationStatusDescriptor describe() {
        boolean configured = isLogLike(mailProvider) || hasText(smtpHost);
        boolean healthy = isLogLike(mailProvider) || configured;
        String mode = isLogLike(mailProvider) ? "mock" : "real";
        String guidance = isLogLike(mailProvider)
                ? "当前使用日志模式邮件。"
                : (configured ? "当前使用真实邮件 provider。" : "如需真实邮件，请配置 SMTP。");
        return descriptor("auth-mail", mailProvider, mode, configured, healthy, guidance);
    }
}
