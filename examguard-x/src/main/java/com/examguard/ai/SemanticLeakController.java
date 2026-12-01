package com.examguard.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class SemanticLeakController {

    @Value("${examguard.ai.semantic-url:http://127.0.0.1:8002/api/ai/detect-semantic-leak}")
    private String semanticUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    @PostMapping(
            value = "/detect-semantic-leak",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<Map> detectSemanticLeak(
            @RequestPart("original_file") MultipartFile originalFile,
            @RequestPart("suspected_file") MultipartFile suspectedFile
    ) throws IOException {

        if (originalFile.isEmpty() || suspectedFile.isEmpty()) {
            return ResponseEntity.badRequest().body(
                    Map.of("success", false, "message", "Both PDF files are required")
            );
        }

        MultipartBodyBuilder builder = new MultipartBodyBuilder();

        builder.part(
                "original_file",
                new ByteArrayResource(originalFile.getBytes()) {
                    @Override
                    public String getFilename() {
                        return originalFile.getOriginalFilename() != null
                                ? originalFile.getOriginalFilename()
                                : "original.pdf";
                    }
                }
        ).contentType(MediaType.APPLICATION_PDF);

        builder.part(
                "suspected_file",
                new ByteArrayResource(suspectedFile.getBytes()) {
                    @Override
                    public String getFilename() {
                        return suspectedFile.getOriginalFilename() != null
                                ? suspectedFile.getOriginalFilename()
                                : "suspected.pdf";
                    }
                }
        ).contentType(MediaType.APPLICATION_PDF);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, HttpEntity<?>> requestBody = builder.build();

        HttpEntity<MultiValueMap<String, HttpEntity<?>>> request =
                new HttpEntity<>(requestBody, headers);

        ResponseEntity<Map> response = restTemplate.exchange(
                semanticUrl,
                HttpMethod.POST,
                request,
                Map.class
        );

        return ResponseEntity.status(response.getStatusCode())
                .body(response.getBody());
    }
}