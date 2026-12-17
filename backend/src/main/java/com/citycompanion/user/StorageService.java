package com.citycompanion.user;

import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

public interface StorageService {
    String storeProfileImage(UUID userId, MultipartFile file);
}
