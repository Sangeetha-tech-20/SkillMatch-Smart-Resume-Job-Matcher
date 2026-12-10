package com.skillmatch.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.skillmatch.dto.dashboard.DashboardResponse;
import com.skillmatch.dto.dashboard.RecentAnalysisResponse;
import com.skillmatch.entity.User;
import com.skillmatch.repository.AnalysisRepository;
import com.skillmatch.repository.ResumeRepository;
import com.skillmatch.security.CurrentUserService;

@Service
public class DashboardService {

    private final ResumeRepository resumeRepository;
    private final AnalysisRepository analysisRepository;
    private final CurrentUserService currentUserService;

    public DashboardService(
            ResumeRepository resumeRepository,
            AnalysisRepository analysisRepository,
            CurrentUserService currentUserService) {
        this.resumeRepository = resumeRepository;
        this.analysisRepository = analysisRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public DashboardResponse getDashboardStats() {
        User user = currentUserService.getCurrentUser();
        Long userId = user.getId();

        List<RecentAnalysisResponse> recentAnalyses = analysisRepository
                .findByUserIdOrderByCreatedAtDesc(userId).stream()
                .limit(5)
                .map(RecentAnalysisResponse::from)
                .toList();

        return new DashboardResponse(
                resumeRepository.countByUserId(userId),
                analysisRepository.countByUserId(userId),
                analysisRepository.averageMatchPercentage(userId),
                analysisRepository.bestMatchPercentage(userId),
                recentAnalyses
        );
    }
}
