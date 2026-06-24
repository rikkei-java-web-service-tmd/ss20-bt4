package com.re.elearning_security_streamapi.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

// We use a dummy URL for Mock API
@FeignClient(name = "certificateClient", url = "https://667b9318bd627f0dcc93006a.mockapi.io/api/v1")
public interface CertificateClient {
    
    @PostMapping("/certificates")
    Map<String, Object> claimCertificate(@RequestBody Map<String, String> request);
}
