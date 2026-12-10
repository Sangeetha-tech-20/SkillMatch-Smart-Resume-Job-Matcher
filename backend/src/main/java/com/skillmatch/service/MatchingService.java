package com.skillmatch.service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.skillmatch.dto.analysis.MatchingResult;

@Service
public class MatchingService {

    public MatchingResult match(List<String> resumeSkills, List<String> requiredSkills) {
        Set<String> resumeSet = normalize(resumeSkills);
        Set<String> requiredSet = normalize(requiredSkills);

        LinkedHashSet<String> matched = new LinkedHashSet<>();
        LinkedHashSet<String> missing = new LinkedHashSet<>();

        for (String skill : requiredSet) {
            if (resumeSet.contains(skill)) {
                matched.add(displayName(skill));
            } else {
                missing.add(displayName(skill));
            }
        }

        LinkedHashSet<String> additional = new LinkedHashSet<>();
        for (String skill : resumeSet) {
            if (!requiredSet.contains(skill)) {
                additional.add(displayName(skill));
            }
        }

        int requiredCount = requiredSet.size();
        int matchedCount = matched.size();
        double percentage = requiredCount == 0
                ? 0.0
                : Math.round((matchedCount * 1000.0 / requiredCount)) / 10.0;

        String overallResult;
        if (percentage >= 80) {
            overallResult = "Excellent match";
        } else if (percentage >= 60) {
            overallResult = "Good match";
        } else if (percentage >= 40) {
            overallResult = "Potential match";
        } else {
            overallResult = "Needs improvement";
        }

        List<String> recommendations = buildRecommendations(missing, percentage);

        return new MatchingResult(
                percentage,
                new ArrayList<>(matched),
                new ArrayList<>(missing),
                new ArrayList<>(additional),
                requiredCount,
                matchedCount,
                overallResult,
                recommendations
        );
    }

    private Set<String> normalize(List<String> skills) {
        if (skills == null) {
            return Set.of();
        }

        LinkedHashSet<String> normalized = new LinkedHashSet<>();
        for (String skill : skills) {
            if (skill != null && !skill.isBlank()) {
                normalized.add(skill.trim().toLowerCase(Locale.ROOT)
                        .replace("node js", "node.js"));
            }
        }
        return normalized;
    }

    private List<String> buildRecommendations(Collection<String> missing, double percentage) {
        List<String> recommendations = new ArrayList<>();
        if (!missing.isEmpty()) {
            recommendations.add("Build practical projects using: " + String.join(", ", missing));
            recommendations.add("Update your resume with verified experience in the missing required skills.");
        } else {
            recommendations.add("Your resume contains the detected required skills. Add measurable project outcomes.");
        }

        if (percentage < 60) {
            recommendations.add("Prioritize a focused skill-learning plan before applying to this role.");
        } else if (percentage >= 80) {
            recommendations.add("Tailor your project and achievement bullets to the job's responsibilities.");
        }
        return recommendations;
    }

    private String displayName(String skill) {
        return switch (skill) {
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
            case "aws" -> "AWS";
            case "jpa" -> "JPA";
            default -> skill.length() <= 3
                    ? skill.toUpperCase(Locale.ROOT)
                    : Character.toUpperCase(skill.charAt(0)) + skill.substring(1);
        };
    }
}
