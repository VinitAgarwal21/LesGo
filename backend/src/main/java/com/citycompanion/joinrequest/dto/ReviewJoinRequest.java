package com.citycompanion.joinrequest.dto;

import jakarta.validation.constraints.NotBlank;

public record ReviewJoinRequest(@NotBlank String decision) {}