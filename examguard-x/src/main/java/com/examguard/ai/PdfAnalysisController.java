
package com.examguard.ai;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class PdfAnalysisController {

    private final RestTemplate restTemplate = new RestTemplate();

    @PostMapping(
            value = "/extract-pdf",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<?> extractPdf(
            @RequestParam("file") MultipartFile file) {

        try {
            if (file == null || file.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Please upload a PDF file."));
            }

            String filename = file.getOriginalFilename();

            if (filename == null ||
                    !filename.toLowerCase().endsWith(".pdf")) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Only PDF files are allowed."));
            }

            String aiUrl =
                    "http://127.0.0.1:8002/api/ai/extract-pdf";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            MultiValueMap<String, Object> body =
                    new LinkedMultiValueMap<>();

            ByteArrayResource resource =
                    new ByteArrayResource(file.getBytes()) {
                        @Override
                        public String getFilename() {
                            return filename;
                        }
                    };

            body.add("file", resource);

            HttpEntity<MultiValueMap<String, Object>> request =
                    new HttpEntity<>(body, headers);

            ResponseEntity<Map> response =
                    restTemplate.postForEntity(
                            aiUrl,
                            request,
                            Map.class
                    );

            return ResponseEntity.status(response.getStatusCode())
                    .body(response.getBody());

        } catch (Exception exception) {
            return ResponseEntity.internalServerError()
                    .body(Map.of(
                            "error", "PDF analysis failed.",
                            "message", exception.getMessage() == null
                                    ? "Unknown error"
                                    : exception.getMessage()
                    ));
        }
    }
}
