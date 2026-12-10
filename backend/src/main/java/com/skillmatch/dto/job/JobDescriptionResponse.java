package com.skillmatch.dto.job;

import java.time.LocalDateTime;
import java.util.List;

import com.skillmatch.entity.ExperienceLevel;
import com.skillmatch.entity.JobDescription;

public record JobDescriptionResponse(
        Long id,
        String jobTitle,
        String companyName,
        ExperienceLevel experienceLevel,
        List<String> extractedSkills,
        LocalDateTime createdAt
) {
    public static JobDescriptionResponse from(JobDescription job) {
        List<String> skills = job.getExtractedSkills() == null
                || job.getExtractedSkills().isBlank()
                ? List.of()
                : List.of(job.getExtractedSkills().split(",")).stream()
                        .map(skill -> skill.trim())
                        .filter(skill -> !skill.isBlank())
                        .toList();

        return new JobDescriptionResponse(
                job.getId(),
                job.getJobTitle(),
                job.getCompanyName(),
                job.getExperienceLevel(),
                skills,
                job.getCreatedAt()
        );
    }
}
