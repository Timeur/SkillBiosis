package com.skillbiosis.controller;

import com.skillbiosis.service.AIImageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/ai")
public class AIController {

    private final AIImageService aiImageService;

    @PostMapping("/generate-image")
    public ResponseEntity<?> generate(@RequestBody Map<String, String> body) {
        String prompt = body.get("prompt");

        try {
            String base64 = aiImageService.generateImage(prompt);
            return ResponseEntity.ok(Map.of("imageBase64", base64));
        } catch (Exception e) {
            return ResponseEntity
                    .badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
