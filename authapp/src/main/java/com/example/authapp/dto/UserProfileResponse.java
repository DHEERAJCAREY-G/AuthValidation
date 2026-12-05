package com.example.authapp.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record UserProfileResponse(
        @Schema(description = "Unique user identifier", example = "1")
        Long id,
        @Schema(description = "Username", example = "jane")
        String username) {
}
