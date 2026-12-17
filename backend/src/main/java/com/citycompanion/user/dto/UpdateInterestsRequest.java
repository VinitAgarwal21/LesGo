package com.citycompanion.user.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record UpdateInterestsRequest(
        @NotNull(message = "Interests set is required")
        @Size(max = 20, message = "You can select at most 20 interests")
        Set<String> interests
) {}
