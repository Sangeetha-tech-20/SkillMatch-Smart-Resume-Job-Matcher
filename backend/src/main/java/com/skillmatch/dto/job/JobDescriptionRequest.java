package com.skillmatch.dto.job;

import com.skillmatch.entity.ExperienceLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record JobDescriptionRequest(
        @NotBlank(message = "Job title is required")
        @Size(max = 180)
        String jobTitle,

        @Size(max = 180)
        String companyName,

        @NotBlank(message = "Job description is required")
        @Size(min = 20, max = 20000)
        String description,

        @NotNull(message = "Experience level is required")
        ExperienceLevel experienceLevel,

        @NotNull(message = "Resume ID is required")
        Long resumeId
) {
}
