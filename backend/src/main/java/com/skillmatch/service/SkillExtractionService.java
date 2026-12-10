package com.skillmatch.service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.stereotype.Service;

@Service
public class SkillExtractionService {

    private static final Map<String, List<String>> SKILL_CATEGORIES = Map.of(
            "Programming", List.of("java", "python", "javascript", "typescript", "c", "c++", "c#", "go", "golang", "ruby", "php", "kotlin", "swift", "rust", "scala"),
            "Framework", List.of("spring boot", "spring", "react", "angular", "vue", "node.js", "express", "django", "flask", "hibernate", "jpa"),
            "Database", List.of("mysql", "postgresql", "mongodb", "redis", "oracle", "sql server", "sqlite", "cassandra"),
            "Cloud & DevOps", List.of("aws", "azure", "gcp", "google cloud", "docker", "kubernetes", "jenkins", "github actions", "terraform", "linux"),
            "Tools", List.of("git", "github", "gitlab", "postman", "maven", "gradle", "jira", "figma", "selenium", "junit", "mockito")
    );

    public List<String> extractSkills(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }

        String normalized = " " + text.toLowerCase(Locale.ROOT)
                .replace("c++", " cplusplus ")
                .replace("c#", " csharp ")
                .replaceAll("[^a-z0-9+#.]+", " ") + " ";

        LinkedHashSet<String> skills = new LinkedHashSet<>();
        for (List<String> categorySkills : SKILL_CATEGORIES.values()) {
            for (String skill : categorySkills) {
                String searchable = skill
                        .replace("c++", "cplusplus")
                        .replace("c#", "csharp");
                if (normalized.contains(" " + searchable + " ")) {
                    skills.add(displayName(skill));
                }
            }
        }

        String lowerText = text.toLowerCase(Locale.ROOT);
        if (lowerText.matches(".*\\bgit\\b.*")) {
            skills.add("Git");
        }
        return new ArrayList<>(skills);
    }

    private String displayName(String skill) {
        return switch (skill) {
            case "golang" -> "Go";
            case "spring boot" -> "Spring Boot";
            case "node.js" -> "Node.js";
            case "github actions" -> "GitHub Actions";
            case "google cloud" -> "Google Cloud";
            case "sql server" -> "SQL Server";
            case "mysql" -> "MySQL";
            case "postgresql" -> "PostgreSQL";
            case "mongodb" -> "MongoDB";
            case "git" -> "Git";
            case "github" -> "GitHub";
            case "gitlab" -> "GitLab";
            case "aws" -> "AWS";
            case "gcp" -> "GCP";
            case "jpa" -> "JPA";
            case "jira" -> "JIRA";
            default -> skill.length() <= 3
                    ? skill.toUpperCase(Locale.ROOT)
                    : Character.toUpperCase(skill.charAt(0)) + skill.substring(1);
        };
    }
}
