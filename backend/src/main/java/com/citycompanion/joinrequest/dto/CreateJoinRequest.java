package com.citycompanion.joinrequest.dto;

import jakarta.validation.constraints.Size;

public record CreateJoinRequest(@Size(max = 500) String message) {}