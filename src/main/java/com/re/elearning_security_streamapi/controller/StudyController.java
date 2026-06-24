package com.re.elearning_security_streamapi.controller;

import com.re.elearning_security_streamapi.dto.ProgressResponse;
import com.re.elearning_security_streamapi.service.StudyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/elearning/study")
@RequiredArgsConstructor
public class StudyController {

    private final StudyService studyService;

    @GetMapping("/my-progress")
    public ResponseEntity<ProgressResponse> getMyProgress(Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(studyService.getMyProgress(email));
    }

    @PostMapping("/{courseId}/claim-certificate")
    public ResponseEntity<Map<String, Object>> claimCertificate(@PathVariable Long courseId, Authentication authentication) {
        String email = authentication.getName();
        Map<String, Object> response = studyService.claimCertificate(email, courseId);
        return ResponseEntity.ok(response);
    }
}
