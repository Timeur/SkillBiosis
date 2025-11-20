package com.skillbiosis.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Base64;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AIImageService {

    @Value("${huggingface.api.key}")
    private String apiKey;

    private static final String HF_MODEL_URL =
            "https://router.huggingface.co/hf-inference/models/stabilityai/stable-diffusion-xl-base-1.0";

    public String generateImage(String prompt) {

        System.out.println("=== HF REQUEST START ===");
        System.out.println("Prompt: " + prompt);

        RestTemplate rest = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(MediaType.parseMediaTypes("image/png"));
        headers.set("Authorization", "Bearer " + apiKey);

        // финальный промпт
        String finalPrompt = """
            %s, minimalist pastel flat illustration, sticker style,
            soft pastel colors, simple geometric shapes, clean minimal design,
            smooth gradients, cute iconography, vector style,
            no text, no watermark, high quality
            """.formatted(prompt);

        // тело запроса HuggingFace
        Map<String, Object> body = Map.of(
                "inputs", finalPrompt,
                "parameters", Map.of(
                        "num_inference_steps", 30,
                        "guidance_scale", 7.5
                )
        );

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        ResponseEntity<byte[]> response = rest.exchange(
                HF_MODEL_URL,
                HttpMethod.POST,
                request,
                byte[].class
        );

        // SUCCESS
        if (response.getStatusCode().is2xxSuccessful()) {
            byte[] bytes = response.getBody();
            System.out.println("HF SUCCESS: " + bytes.length + " bytes");

            return "data:image/png;base64," +
                    Base64.getEncoder().encodeToString(bytes);
        }

        // FAILURE
        String errorBody = response.hasBody()
                ? new String(response.getBody())
                : "<no body>";

        System.out.println("HF ERROR STATUS: " + response.getStatusCode());
        System.out.println("HF ERROR BODY: " + errorBody);

        throw new RuntimeException("HuggingFace API error: " + response.getStatusCode());
    }
}
