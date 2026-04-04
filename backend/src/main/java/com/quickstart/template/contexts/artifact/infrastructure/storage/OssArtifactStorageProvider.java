package com.quickstart.template.contexts.artifact.infrastructure.storage;

import com.aliyun.oss.OSS;
import com.aliyun.oss.model.OSSObject;
import com.quickstart.template.contexts.artifact.application.ArtifactStorageException;
import com.quickstart.template.contexts.artifact.application.storage.ArtifactStorageProvider;
import com.quickstart.template.contexts.artifact.application.storage.ArtifactStorageRequest;
import com.quickstart.template.contexts.artifact.application.storage.StoredArtifactPayload;
import com.quickstart.template.contexts.artifact.domain.Artifact;
import com.quickstart.template.platform.config.OssConfig;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.UUID;

@Component
@ConditionalOnBean({OSS.class, OssConfig.OssProperties.class})
public class OssArtifactStorageProvider implements ArtifactStorageProvider {
    private final OSS ossClient;
    private final OssConfig.OssProperties ossProperties;

    public OssArtifactStorageProvider(OSS ossClient, OssConfig.OssProperties ossProperties) {
        this.ossClient = ossClient;
        this.ossProperties = ossProperties;
    }

    @Override
    public String getProviderName() {
        return "oss";
    }

    @Override
    public StoredArtifactPayload storeGeneratedArtifact(ArtifactStorageRequest request) {
        String objectKey = buildObjectKey(request);
        byte[] contentBytes = safeContent(request.content()).getBytes(StandardCharsets.UTF_8);
        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(contentBytes)) {
            ossClient.putObject(ossProperties.getBucketName(), objectKey, inputStream);
        } catch (Exception exception) {
            throw new ArtifactStorageException("OSS artifact upload failed", exception);
        }

        return new StoredArtifactPayload(
                getProviderName(),
                "REFERENCE",
                objectKey,
                buildUrl(objectKey),
                truncatePreview(request.content())
        );
    }

    @Override
    public String readArtifactContent(Artifact artifact) {
        if (artifact.getStorageKey() == null || artifact.getStorageKey().isBlank()) {
            return artifact.getContent();
        }

        try (OSSObject object = ossClient.getObject(ossProperties.getBucketName(), artifact.getStorageKey())) {
            return new String(object.getObjectContent().readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new ArtifactStorageException("Failed to read OSS artifact content", exception);
        } catch (Exception exception) {
            throw new ArtifactStorageException("Failed to read OSS artifact content", exception);
        }
    }

    private String buildObjectKey(ArtifactStorageRequest request) {
        LocalDate today = LocalDate.now();
        String folder = normalizeFolder(ossProperties.getFolder());
        String workflowType = request.run().getWorkflowType() == null ? "run" : request.run().getWorkflowType();
        return folder
                + today.getYear() + "/"
                + today.getMonthValue() + "/"
                + today.getDayOfMonth() + "/"
                + workflowType + "-"
                + request.run().getId() + "-"
                + UUID.randomUUID() + ".txt";
    }

    private String buildUrl(String objectKey) {
        if (ossProperties.getCdnDomain() != null && !ossProperties.getCdnDomain().isBlank()) {
            return trimTrailingSlash(ossProperties.getCdnDomain()) + "/" + objectKey;
        }
        return "https://" + ossProperties.getBucketName() + "." + ossProperties.getEndpoint() + "/" + objectKey;
    }

    private String normalizeFolder(String folder) {
        if (folder == null || folder.isBlank()) {
            return "";
        }
        return folder.endsWith("/") ? folder : folder + "/";
    }

    private String trimTrailingSlash(String value) {
        if (value == null) {
            return "";
        }
        return value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }

    private String safeContent(String value) {
        return value == null ? "" : value;
    }

    private String truncatePreview(String value) {
        String content = safeContent(value);
        return content.length() > 2000 ? content.substring(0, 2000) : content;
    }
}
