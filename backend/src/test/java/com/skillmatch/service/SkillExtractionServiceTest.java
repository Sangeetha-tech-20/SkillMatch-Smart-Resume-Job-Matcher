package com.skillmatch.service;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class SkillExtractionServiceTest {

    private final SkillExtractionService service = new SkillExtractionService();

    @Test
    void extractsProgrammingFrameworkDatabaseAndToolSkills() {
        List<String> skills = service.extractSkills(
                "Experienced Java and Spring Boot developer using React, MySQL, Docker and Git.");

        assertTrue(skills.contains("Java"), "Extracted skills: " + skills);
        assertTrue(skills.contains("Spring Boot"), "Extracted skills: " + skills);
        assertTrue(skills.contains("React"), "Extracted skills: " + skills);
        assertTrue(skills.contains("MySQL"), "Extracted skills: " + skills);
        assertTrue(skills.contains("Docker"), "Extracted skills: " + skills);
        assertTrue(skills.contains("Git"), "Extracted skills: " + skills);
    }

    @Test
    void emptyTextReturnsNoSkills() {
        assertTrue(service.extractSkills("   ").isEmpty());
    }
}
