package com.quickstart.template.contexts.integration.application.status;

import com.quickstart.template.contexts.artifact.application.storage.ArtifactStorageRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ArtifactStorageIntegrationContributor extends AbstractIntegrationCapabilityContributor {
    private final ArtifactStorageRegistry artifactStorageRegistry;
    private final String configuredProvider;
    private final String ossAccessKeyId;

    public ArtifactStorageIntegrationContributor(
            ArtifactStorageRegistry artifactStorageRegistry,
            @Value("${app.artifact.storage.provider:local}") String configuredProvider,
            @Value("${aliyun.oss.access-key-id:}") String ossAccessKeyId
    ) {
        this.artifactStorageRegistry = artifactStorageRegistry;
        this.configuredProvider = configuredProvider;
        this.ossAccessKeyId = ossAccessKeyId;
    }

    @Override
    public int getOrder() {
        return 30;
    }

    @Override
    public com.quickstart.template.contexts.integration.application.IntegrationStatusDescriptor describe() {
        String activeProvider = artifactStorageRegistry.getActiveProvider().getProviderName();
        boolean configured = isLocalLike(configuredProvider)
                || ("oss".equalsIgnoreCase(configuredProvider) && hasText(ossAccessKeyId));
        String guidance;
        if ("oss".equalsIgnoreCase(activeProvider) && configured) {
            guidance = "当前使用 OSS artifact 存储。";
        } else if ("oss".equalsIgnoreCase(configuredProvider) && !configured) {
            guidance = "OSS 未配置完整，artifact 运行时已回退到 local 存储。";
        } else {
            guidance = "当前使用本地 artifact 存储。";
        }
        return descriptor("artifact-storage", activeProvider, activeProvider, configured, true, guidance);
    }
}
