package com.skillmatch.dto.resume;

import java.time.LocalDateTime;
import java.util.List;

import com.skillmatch.entity.Resume;

public record ResumeResponse(
        Long id,
        String originalFilename,
        long fileSize,
        String contentType,
        List<String> extractedSkills,
        boolean textExtracted,
        String extractionMessage,
        LocalDateTime uploadedAt
) {
    public static ResumeResponse from(Resume resume) {
        List<String> skills = resume.getExtractedSkills() == null
                || resume.getExtractedSkills().isBlank()
                ? List.of()
                : List.of(resume.getExtractedSkills().split(","))
                        .stream()
                        .map(skill -> skill.trim())
                        .filter(skill -> !skill.isBlank())
                        .toList();

        boolean textExtracted = resume.getExtractedText() != null
                && !resume.getExtractedText().isBlank();

        return new ResumeResponse(
                resume.getId(),
                resume.getOriginalFilename(),
                resume.getFileSize(),
                resume.getContentType(),
                skills,
                textExtracted,
                textExtracted ? "Resume text extracted successfully" :
                        "Text extraction unavailable. The PDF may be scanned or image-based.",
                resume.getUploadedAt()
        );
    }
}
