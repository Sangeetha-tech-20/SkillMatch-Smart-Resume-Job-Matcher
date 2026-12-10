package com.skillmatch.dto.profile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProfileUpdateRequest(
        @NotBlank(message = "Full name is required")
        @Size(max = 120)
        String fullName,

        @Size(max = 30)
        String phone,

        @Size(max = 180)
        String headline,

        @Size(max = 20)
        String preferredTheme
) {
}
