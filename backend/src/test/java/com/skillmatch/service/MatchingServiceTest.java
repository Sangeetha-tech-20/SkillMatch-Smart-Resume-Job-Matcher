package com.skillmatch.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.skillmatch.dto.analysis.MatchingResult;

class MatchingServiceTest {

    private final MatchingService matchingService = new MatchingService();

    @Test
    void calculatesMatchedMissingAdditionalAndPercentage() {
        MatchingResult result = matchingService.match(
                List.of("Java", "Spring Boot", "MySQL", "Git", "Docker"),
                List.of("Java", "Spring Boot", "React", "MySQL", "Git")
        );

        assertEquals(80.0, result.matchPercentage());
        assertEquals(4, result.matchedSkillCount());
        assertEquals(5, result.requiredSkillCount());
        assertTrue(result.matchedSkills().contains("Java"));
        assertTrue(result.missingSkills().contains("React"));
        assertTrue(result.additionalSkills().contains("Docker"));
        assertEquals("Excellent match", result.overallResult());
    }

    @Test
    void handlesEmptyRequiredSkillsSafely() {
        MatchingResult result = matchingService.match(List.of("Java"), List.of());

        assertEquals(0.0, result.matchPercentage());
        assertEquals(0, result.requiredSkillCount());
        assertTrue(result.additionalSkills().contains("Java"));
    }

    @Test
    void handlesEmptyResumeSkillsSafely() {
        MatchingResult result = matchingService.match(List.of(), List.of("Java", "Spring Boot"));

        assertEquals(0.0, result.matchPercentage());
        assertEquals(2, result.missingSkills().size());
        assertTrue(result.recommendations().size() >= 2);
    }
}
