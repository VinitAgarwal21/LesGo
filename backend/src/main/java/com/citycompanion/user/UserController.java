package com.citycompanion.user;

import com.citycompanion.auth.UserPrincipal;
import com.citycompanion.common.exception.ResourceNotFoundException;
import com.citycompanion.user.dto.UpdateInterestsRequest;
import com.citycompanion.user.dto.UpdateLocationRequest;
import com.citycompanion.user.dto.UpdateProfileRequest;
import com.citycompanion.user.dto.UserMeDto;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashSet;
import java.util.Set;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserRepository repository;

    public UserController(UserRepository repository) { this.repository = repository; }

    @GetMapping("/me")
    public UserMeDto me(@AuthenticationPrincipal UserPrincipal principal) {
        return UserMeDto.from(repository.findById(principal.userId())
            .orElseThrow(() -> new ResourceNotFoundException("User not found")));
    }

    @PatchMapping("/me/profile")
    @Transactional
    public UserMeDto updateProfile(@AuthenticationPrincipal UserPrincipal principal,
                                   @Valid @RequestBody UpdateProfileRequest request) {
        User user = repository.findById(principal.userId())
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (request.name() != null) user.setName(request.name().trim());
        if (request.bio() != null) user.setBio(request.bio().trim());
        if (request.city() != null) user.setCity(request.city().trim());
        if (request.profileImage() != null) user.setProfileImage(request.profileImage().trim());
        if (request.notificationsEnabled() != null) user.setNotificationsEnabled(request.notificationsEnabled());
        if (request.notificationRadiusKm() != null) user.setNotificationRadiusKm(request.notificationRadiusKm());
        return UserMeDto.from(repository.save(user));
    }

    @PatchMapping("/me/location")
    @Transactional
    public UserMeDto updateLocation(@AuthenticationPrincipal UserPrincipal principal,
                                    @Valid @RequestBody UpdateLocationRequest request) {
        User user = repository.findById(principal.userId())
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setCity(request.city() == null ? null : request.city().trim());
        user.setLatitude(request.latitude());
        user.setLongitude(request.longitude());
        return UserMeDto.from(repository.save(user));
    }

    @PatchMapping("/me/interests")
    @Transactional
    public UserMeDto updateInterests(@AuthenticationPrincipal UserPrincipal principal,
                                     @Valid @RequestBody UpdateInterestsRequest request) {
        User user = repository.findById(principal.userId())
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        Set<String> normalized = new LinkedHashSet<>();
        if (request.interests() != null) {
            for (String interest : request.interests()) {
                if (interest != null && !interest.isBlank()) normalized.add(interest.trim().toUpperCase());
            }
        }
        user.setInterests(normalized);
        return UserMeDto.from(repository.save(user));
    }
}
