package com.skillmatch;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.ByteArrayOutputStream;
import java.util.UUID;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestPropertySource(properties = "app.storage.upload-dir=target/test-uploads")
@SuppressWarnings("null")
class ResumeAnalysisIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void userCanRegisterUploadResumeAnalyzeJobAndViewHistory() throws Exception {
        String email = "phase10-" + UUID.randomUUID() + "@example.test";
        String password = "StrongPass123";

        MvcResult registration = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RegisterPayload(
                                "Phase Ten User", email, password))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andReturn();
        JsonNode registrationJson = objectMapper.readTree(registration.getResponse().getContentAsString());
        String token = registrationJson.path("accessToken").asText();

        MvcResult login = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginPayload(email, password, false))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andReturn();
        token = objectMapper.readTree(login.getResponse().getContentAsString())
                .path("accessToken").asText();

        MockMultipartFile pdf = new MockMultipartFile(
                "file", "resume.pdf", "application/pdf", createResumePdf());
        MvcResult upload = mockMvc.perform(multipart("/api/resumes")
                        .file(pdf)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.textExtracted").value(true))
                .andExpect(jsonPath("$.extractedSkills").isArray())
                .andReturn();
        long resumeId = objectMapper.readTree(upload.getResponse().getContentAsString())
                .path("id").asLong();

        String jobRequest = objectMapper.writeValueAsString(new AnalysisPayload(
                "Java Developer",
                "SkillMatch Test Co",
                "Looking for Java Spring Boot React MySQL Docker and Git experience.",
                "MID",
                resumeId
        ));
        MvcResult analysis = mockMvc.perform(post("/api/analyses")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jobRequest))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.matchPercentage", greaterThanOrEqualTo(0.0)))
                .andExpect(jsonPath("$.matchedSkills").isArray())
                .andExpect(jsonPath("$.missingSkills").isArray())
                .andExpect(jsonPath("$.recommendations").isArray())
                .andReturn();
        long analysisId = objectMapper.readTree(analysis.getResponse().getContentAsString())
                .path("id").asLong();

        mockMvc.perform(get("/api/analyses/{id}", analysisId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(analysisId));

        mockMvc.perform(get("/api/analyses")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(analysisId));

        mockMvc.perform(get("/api/dashboard")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalResumes").value(1))
                .andExpect(jsonPath("$.totalAnalyses").value(1));

        mockMvc.perform(get("/api/dashboard"))
                .andExpect(status().isUnauthorized());

        MvcResult otherRegistration = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RegisterPayload(
                                "Another User", "other-" + UUID.randomUUID() + "@example.test", password))))
                .andExpect(status().isCreated())
                .andReturn();
        String otherToken = objectMapper.readTree(otherRegistration.getResponse().getContentAsString())
                .path("accessToken").asText();

        mockMvc.perform(get("/api/resumes/{id}", resumeId)
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/analyses/{id}", analysisId)
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isNotFound());
    }

    private byte[] createResumePdf() throws Exception {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);
            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                content.beginText();
                content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 12);
                content.newLineAtOffset(50, 700);
                content.showText("Java Spring Boot React MySQL Docker Git resume");
                content.endText();
            }
            document.save(output);
        }
        return output.toByteArray();
    }

    private record RegisterPayload(String fullName, String email, String password) {
    }

        private record LoginPayload(String email, String password, boolean rememberMe) {
        }

    private record AnalysisPayload(
            String jobTitle,
            String companyName,
            String description,
            String experienceLevel,
            Long resumeId) {
    }
}
