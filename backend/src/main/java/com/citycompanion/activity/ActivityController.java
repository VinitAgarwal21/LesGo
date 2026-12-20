package com.citycompanion.activity;

import com.citycompanion.activity.dto.ActivityResponse;
import com.citycompanion.activity.dto.CreateActivityRequest;
import com.citycompanion.auth.UserPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/events")
public class ActivityController {

    private final ActivityService activityService;

    public ActivityController(ActivityService activityService) {
        this.activityService = activityService;
    }

    @GetMapping
    public List<ActivityResponse> list() {
        return activityService.listActive();
    }

    @GetMapping("/nearby")
    public List<ActivityResponse> nearby(@RequestParam double latitude,
                                        @RequestParam double longitude,
                                        @RequestParam(defaultValue = "10") double radiusKm) {
        return activityService.findNearby(latitude, longitude, radiusKm * 1000.0);
    }

    @GetMapping("/{id}")
    public ActivityResponse get(@PathVariable UUID id) {
        return activityService.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ActivityResponse create(@AuthenticationPrincipal UserPrincipal principal,
                                   @Valid @RequestBody CreateActivityRequest request) {
        return activityService.create(principal.userId(), request);
    }
}
