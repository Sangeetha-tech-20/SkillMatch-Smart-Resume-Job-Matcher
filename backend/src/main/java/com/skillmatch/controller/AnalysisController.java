package com.skillmatch.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.skillmatch.dto.analysis.AnalysisResponse;
import com.skillmatch.dto.job.JobDescriptionRequest;
import com.skillmatch.service.AnalysisService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class AnalysisController {

    private final AnalysisService analysisService;

    public AnalysisController(AnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    @PostMapping("/jobs/analyze")
    public ResponseEntity<AnalysisResponse> analyze(@Valid @RequestBody JobDescriptionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(analysisService.analyze(request));
    }

    @PostMapping("/analyses")
    public ResponseEntity<AnalysisResponse> create(@Valid @RequestBody JobDescriptionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(analysisService.analyze(request));
    }

    @GetMapping("/analyses")
    public ResponseEntity<List<AnalysisResponse>> findAll(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return ResponseEntity.ok(analysisService.findAll(search, from, to));
    }

    @GetMapping("/analyses/{id}")
    public ResponseEntity<AnalysisResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(analysisService.findById(id));
    }

    @DeleteMapping("/analyses/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        analysisService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
