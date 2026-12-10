package com.skillmatch.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.skillmatch.config.FileStorageConfig;
import com.skillmatch.dto.resume.ResumeResponse;
import com.skillmatch.entity.Resume;
import com.skillmatch.entity.User;
import com.skillmatch.exception.BadRequestException;
import com.skillmatch.exception.ResourceNotFoundException;
import com.skillmatch.repository.ResumeRepository;
import com.skillmatch.security.CurrentUserService;

@Service
public class ResumeService {

    private static final long MAX_FILE_SIZE = 5L * 1024 * 1024;

    private final ResumeRepository resumeRepository;
    private final CurrentUserService currentUserService;
    private final PdfExtractionService pdfExtractionService;
    private final SkillExtractionService skillExtractionService;
    private final FileStorageConfig fileStorageConfig;

    public ResumeService(
            ResumeRepository resumeRepository,
            CurrentUserService currentUserService,
            PdfExtractionService pdfExtractionService,
            SkillExtractionService skillExtractionService,
            FileStorageConfig fileStorageConfig) {
        this.resumeRepository = resumeRepository;
        this.currentUserService = currentUserService;
        this.pdfExtractionService = pdfExtractionService;
        this.skillExtractionService = skillExtractionService;
        this.fileStorageConfig = fileStorageConfig;
    }

    @Transactional
    public ResumeResponse upload(MultipartFile file) {
        validateFile(file);

        User user = currentUserService.getCurrentUser();
        String originalFilename = sanitizeFilename(file.getOriginalFilename());

        try {
            Files.createDirectories(fileStorageConfig.getUploadDirectory());
            String storedFilename = user.getId() + "-" + UUID.randomUUID() + ".pdf";
            Path destination = fileStorageConfig.getUploadDirectory().resolve(storedFilename);
            Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);

            String extractedText;
            try {
                extractedText = pdfExtractionService.extractText(Files.newInputStream(destination));
            } catch (IOException extractionException) {
                extractedText = "";
            }

            List<String> skills = skillExtractionService.extractSkills(extractedText);

            Resume resume = new Resume();
            resume.setUser(user);
            resume.setOriginalFilename(originalFilename);
            resume.setStoredFilename(storedFilename);
            resume.setFileSize(file.getSize());
            resume.setContentType("application/pdf");
            resume.setExtractedText(extractedText);
            resume.setExtractedSkills(String.join(",", skills));

            return ResumeResponse.from(resumeRepository.save(resume));
        } catch (IOException exception) {
            throw new BadRequestException("Could not store or read the uploaded resume PDF");
        }
    }

    @Transactional(readOnly = true)
    public List<ResumeResponse> findAll() {
        Long userId = currentUserService.getCurrentUser().getId();
        return resumeRepository.findByUserIdOrderByUploadedAtDesc(userId).stream()
                .map(ResumeResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ResumeResponse findById(Long id) {
        Resume resume = findOwnedResume(id);
        return ResumeResponse.from(resume);
    }

    @Transactional
    public void delete(Long id) {
        Resume resume = findOwnedResume(id);

        try {
            Files.deleteIfExists(fileStorageConfig.getUploadDirectory()
                    .resolve(resume.getStoredFilename()));
        } catch (IOException exception) {
            throw new BadRequestException("Could not delete the resume file");
        }

        resumeRepository.delete(resume);
    }

    private Resume findOwnedResume(Long id) {
        Long userId = currentUserService.getCurrentUser().getId();
        return resumeRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found"));
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Please select a PDF resume");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BadRequestException("PDF must be 5 MB or smaller");
        }

        String filename = file.getOriginalFilename();
        if (filename == null || !filename.toLowerCase().endsWith(".pdf")) {
            throw new BadRequestException("Only PDF files are supported");
        }

        if (!"application/pdf".equalsIgnoreCase(file.getContentType())
                && !"application/octet-stream".equalsIgnoreCase(file.getContentType())) {
            throw new BadRequestException("Only PDF files are supported");
        }

        try {
            byte[] header = new byte[5];
            int read = file.getInputStream().read(header);
            if (read < 5 || !new String(header).startsWith("%PDF-")) {
                throw new BadRequestException("The selected file is not a valid PDF");
            }
        } catch (IOException exception) {
            throw new BadRequestException("Could not validate the PDF file");
        }
    }

    private String sanitizeFilename(String filename) {
        if (filename == null || filename.isBlank()) {
            return "resume.pdf";
        }
        return Path.of(filename).getFileName().toString().replaceAll("[^a-zA-Z0-9._ -]", "_");
    }
}
