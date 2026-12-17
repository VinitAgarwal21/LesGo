package com.citycompanion.user;

import com.citycompanion.common.exception.BadRequestException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Service
@ConditionalOnProperty(name = "app.storage.mode", havingValue = "local", matchIfMissing = true)
public class LocalStorageService implements StorageService {

    private static final Set<String> ALLOWED_TYPES = Set.of(
            "image/jpeg", "image/png", "image/webp"
    );

    private final Path uploadRoot;

    public LocalStorageService(@Value("${app.storage.local-dir:./uploads}") String localDir) {
        this.uploadRoot = Paths.get(localDir).toAbsolutePath().normalize();
    }

    @Override
    public String storeProfileImage(UUID userId, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Profile image file cannot be empty");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType)) {
            throw new BadRequestException("Only JPEG, PNG, and WEBP images are supported");
        }
        String ext = switch (contentType) {
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> ".jpg";
        };
        try {
            Path userDir = uploadRoot.resolve("profiles");
            Files.createDirectories(userDir);
            String filename = userId + "-" + UUID.randomUUID().toString().substring(0, 8) + ext;
            Path target = userDir.resolve(filename).normalize();
            if (!target.startsWith(userDir)) {
                throw new BadRequestException("Invalid upload path");
            }
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/profiles/" + filename;
        } catch (IOException e) {
            throw new IllegalStateException("Failed to store profile image", e);
        }
    }
}
