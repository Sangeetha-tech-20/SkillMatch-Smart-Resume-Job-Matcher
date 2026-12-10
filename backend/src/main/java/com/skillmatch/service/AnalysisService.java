package com.skillmatch.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.skillmatch.dto.analysis.AnalysisResponse;
import com.skillmatch.dto.analysis.MatchingResult;
import com.skillmatch.dto.job.JobDescriptionRequest;
import com.skillmatch.dto.job.JobDescriptionResponse;
import com.skillmatch.dto.resume.ResumeResponse;
import com.skillmatch.entity.Analysis;
import com.skillmatch.entity.AnalysisSkill;
import com.skillmatch.entity.JobDescription;
import com.skillmatch.entity.Recommendation;
import com.skillmatch.entity.RecommendationPriority;
import com.skillmatch.entity.Resume;
import com.skillmatch.entity.SkillStatus;
import com.skillmatch.entity.User;
import com.skillmatch.exception.BadRequestException;
import com.skillmatch.exception.ResourceNotFoundException;
import com.skillmatch.repository.AnalysisRepository;
import com.skillmatch.repository.AnalysisSkillRepository;
import com.skillmatch.repository.JobDescriptionRepository;
import com.skillmatch.repository.RecommendationRepository;
import com.skillmatch.repository.ResumeRepository;
import com.skillmatch.security.CurrentUserService;

@Service
@SuppressWarnings("null")
public class AnalysisService {

    private final AnalysisRepository analysisRepository;
    private final AnalysisSkillRepository analysisSkillRepository;
    private final RecommendationRepository recommendationRepository;
    private final JobDescriptionRepository jobDescriptionRepository;
    private final ResumeRepository resumeRepository;
    private final SkillExtractionService skillExtractionService;
    private final MatchingService matchingService;
    private final CurrentUserService currentUserService;

    public AnalysisService(
            AnalysisRepository analysisRepository,
            AnalysisSkillRepository analysisSkillRepository,
            RecommendationRepository recommendationRepository,
            JobDescriptionRepository jobDescriptionRepository,
            ResumeRepository resumeRepository,
            SkillExtractionService skillExtractionService,
            MatchingService matchingService,
            CurrentUserService currentUserService) {
        this.analysisRepository = analysisRepository;
        this.analysisSkillRepository = analysisSkillRepository;
        this.recommendationRepository = recommendationRepository;
        this.jobDescriptionRepository = jobDescriptionRepository;
        this.resumeRepository = resumeRepository;
        this.skillExtractionService = skillExtractionService;
        this.matchingService = matchingService;
        this.currentUserService = currentUserService;
    }

    @Transactional
    public AnalysisResponse analyze(JobDescriptionRequest request) {
        User user = currentUserService.getCurrentUser();
        Resume resume = resumeRepository.findByIdAndUserId(request.resumeId(), user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found"));

        if (resume.getExtractedText() == null || resume.getExtractedText().isBlank()) {
            throw new BadRequestException("The resume has no extractable text. Upload a text-based PDF.");
        }

        List<String> resumeSkills = parseSkills(resume.getExtractedSkills());
        List<String> requiredSkills = skillExtractionService.extractSkills(request.description());

        JobDescription job = new JobDescription();
        job.setUser(user);
        job.setJobTitle(request.jobTitle().trim());
        job.setCompanyName(request.companyName() == null ? null : request.companyName().trim());
        job.setDescriptionText(request.description().trim());
        job.setExperienceLevel(request.experienceLevel());
        job.setExtractedSkills(String.join(",", requiredSkills));
        JobDescription savedJob = jobDescriptionRepository.save(job);

        MatchingResult result = matchingService.match(resumeSkills, requiredSkills);

        Analysis analysis = new Analysis();
        analysis.setUser(user);
        analysis.setResume(resume);
        analysis.setJobDescription(savedJob);
        analysis.setMatchPercentage(result.matchPercentage());
        analysis.setRequiredSkillCount(result.requiredSkillCount());
        analysis.setMatchedSkillCount(result.matchedSkillCount());
        analysis.setOverallResult(result.overallResult());
        Analysis savedAnalysis = analysisRepository.save(analysis);

        saveAnalysisSkills(savedAnalysis, result);
        saveRecommendations(savedAnalysis, result.recommendations());

        return buildResponse(savedAnalysis);
    }

    @Transactional(readOnly = true)
    public AnalysisResponse findById(Long id) {
        Analysis analysis = findOwnedAnalysis(id);
        return buildResponse(analysis);
    }

    @Transactional(readOnly = true)
    public List<AnalysisResponse> findAll() {
        return findAll(null, null, null);
    }

    @Transactional(readOnly = true)
    public List<AnalysisResponse> findAll(String search, LocalDate fromDate, LocalDate toDate) {
        Long userId = currentUserService.getCurrentUser().getId();
        List<Analysis> analyses = analysisRepository.findByUserIdOrderByCreatedAtDesc(userId);
        String normalizedSearch = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);

        List<AnalysisResponse> responses = new ArrayList<>();
        for (Analysis analysis : analyses) {
            String jobTitle = analysis.getJobDescription().getJobTitle();
            String companyName = analysis.getJobDescription().getCompanyName();
            boolean matchesSearch = normalizedSearch.isEmpty()
                    || (jobTitle != null && jobTitle.toLowerCase(Locale.ROOT).contains(normalizedSearch))
                    || (companyName != null && companyName.toLowerCase(Locale.ROOT).contains(normalizedSearch));

            boolean matchesFrom = fromDate == null
                    || !analysis.getCreatedAt().isBefore(fromDate.atStartOfDay());
            boolean matchesTo = toDate == null
                    || !analysis.getCreatedAt().isAfter(toDate.plusDays(1).atStartOfDay());

            if (matchesSearch && matchesFrom && matchesTo) {
                responses.add(buildResponse(analysis));
            }
        }
        return responses;
    }

    @Transactional
    public void delete(Long id) {
        Analysis analysis = findOwnedAnalysis(id);

        for (AnalysisSkill skill : analysisSkillRepository.findByAnalysisIdOrderBySkillNameAsc(id)) {
            analysisSkillRepository.delete(skill);
        }
        for (Recommendation recommendation : recommendationRepository.findByAnalysisIdOrderByPriorityAsc(id)) {
            recommendationRepository.delete(recommendation);
        }
        analysisRepository.delete(analysis);
    }

    private Analysis findOwnedAnalysis(Long id) {
        Long userId = currentUserService.getCurrentUser().getId();
        return analysisRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Analysis not found"));
    }

    private void saveAnalysisSkills(Analysis analysis, MatchingResult result) {
        for (String skill : result.matchedSkills()) {
            saveSkill(analysis, skill, "Matched", SkillStatus.MATCHED);
        }
        for (String skill : result.missingSkills()) {
            saveSkill(analysis, skill, "Missing", SkillStatus.MISSING);
        }
        for (String skill : result.additionalSkills()) {
            saveSkill(analysis, skill, "Additional", SkillStatus.ADDITIONAL);
        }
    }

    private void saveSkill(Analysis analysis, String name, String category, SkillStatus status) {
        AnalysisSkill skill = new AnalysisSkill();
        skill.setAnalysis(analysis);
        skill.setSkillName(name);
        skill.setCategory(category);
        skill.setSkillStatus(status);
        analysisSkillRepository.save(skill);
    }

    private void saveRecommendations(Analysis analysis, List<String> texts) {
        for (int index = 0; index < texts.size(); index++) {
            Recommendation recommendation = new Recommendation();
            recommendation.setAnalysis(analysis);
            recommendation.setTitle(index == 0 ? "Skill improvement plan" : "Career action");
            recommendation.setDescription(texts.get(index));
            recommendation.setPriority(index == 0 ? RecommendationPriority.HIGH : RecommendationPriority.MEDIUM);
            recommendationRepository.save(recommendation);
        }
    }

    private AnalysisResponse buildResponse(Analysis analysis) {
        List<AnalysisSkill> skills = analysisSkillRepository.findByAnalysisIdOrderBySkillNameAsc(analysis.getId());

        List<String> matched = skills.stream()
                .filter(skill -> skill.getSkillStatus() == SkillStatus.MATCHED)
                .map(skill -> skill.getSkillName()).toList();
        List<String> missing = skills.stream()
                .filter(skill -> skill.getSkillStatus() == SkillStatus.MISSING)
                .map(skill -> skill.getSkillName()).toList();
        List<String> additional = skills.stream()
                .filter(skill -> skill.getSkillStatus() == SkillStatus.ADDITIONAL)
                .map(skill -> skill.getSkillName()).toList();
        List<String> recommendations = recommendationRepository
                .findByAnalysisIdOrderByPriorityAsc(analysis.getId()).stream()
                .map(recommendation -> recommendation.getDescription()).toList();

        return new AnalysisResponse(
                analysis.getId(),
                analysis.getMatchPercentage(),
                analysis.getRequiredSkillCount(),
                analysis.getMatchedSkillCount(),
                analysis.getOverallResult(),
                matched,
                missing,
                additional,
                recommendations,
                ResumeResponse.from(analysis.getResume()),
                JobDescriptionResponse.from(analysis.getJobDescription()),
                analysis.getCreatedAt()
        );
    }

    private List<String> parseSkills(String extractedSkills) {
        if (extractedSkills == null || extractedSkills.isBlank()) {
            return List.of();
        }
        return List.of(extractedSkills.split(",")).stream()
                .map(skill -> skill.trim())
                .filter(skill -> !skill.isBlank())
                .toList();
    }
}
