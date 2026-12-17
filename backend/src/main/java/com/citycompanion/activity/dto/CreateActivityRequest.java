package com.citycompanion.activity.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record CreateActivityRequest(
        @NotBlank @Size(max = 160) String title,
        @NotBlank String description,
        @NotBlank @Size(max = 32) String category,
        @Size(max = 120) String city,
        @NotBlank @Size(max = 255) String locationName,
        @DecimalMin("-90.0") @DecimalMax("90.0") double latitude,
        @DecimalMin("-180.0") @DecimalMax("180.0") double longitude,
        @NotNull @Future Instant startTime,
        @NotNull Instant endTime,
        @Positive int maxParticipants
) {}