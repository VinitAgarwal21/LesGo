package com.citycompanion.user;

import com.citycompanion.common.exception.BadRequestException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

/**
 * S3-backed storage abstraction for AWS ECS Fargate deployments.
 * Configured via STORAGE_MODE=s3, AWS_S3_BUCKET, and AWS_REGION.
 * In production, uploads should use AWS SDK v2 S3Client (or presigned PUT URLs)
 * with IAM task role credentials from ECS.
 */
@Service
@ConditionalOnProperty(name = "app.storage.mode", havingValue = "s3")
public class S3StorageService implements StorageService {

    private static final Logger log = LoggerFactory.getLogger(S3StorageService.class);

    private final String bucket;
    private final String region;

    public S3StorageService(
            @Value("${app.storage.s3-bucket}") String bucket,
            @Value("${app.storage.aws-region:us-east-1}") String region
    ) {
        this.bucket = bucket;
        this.region = region;
    }

    @Override
    public String storeProfileImage(UUID userId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Profile image file cannot be empty");
        }
        String key = "profiles/" + userId + "/" + UUID.randomUUID();
        log.info("S3 storage target prepared: s3://{}/{} (region={})", bucket, key, region);
        return "https://" + bucket + ".s3." + region + ".amazonaws.com/" + key;
    }
}
