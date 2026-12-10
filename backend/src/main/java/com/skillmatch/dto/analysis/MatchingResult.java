package com.skillmatch.dto.analysis;

import java.util.List;

public record MatchingResult(
        double matchPercentage,
        List<String> matchedSkills,
        List<String> missingSkills,
        List<String> additionalSkills,
        int requiredSkillCount,
        int matchedSkillCount,
        String overallResult,
        List<String> recommendations
) {
}
