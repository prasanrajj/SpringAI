package com.prasanna.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class GeminiImageService {

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String apiKey;
    private final String model;

    public GeminiImageService(
            @Value("${spring.ai.google.genai.api-key}") String apiKey,
            @Value("${google.gemini.image.model}") String model) {

        this.apiKey = apiKey;
        this.model = model;

        this.objectMapper = new ObjectMapper();

        this.restClient = RestClient.builder()
                .baseUrl("https://generativelanguage.googleapis.com")
                .build();
    }

    public ImageResult generate(String prompt) {

        try {

            Map<String, Object> textPart =
                    Map.of(
                            "text",
                            prompt
                    );

            Map<String, Object> contents =
                    Map.of(
                            "parts",
                            List.of(textPart)
                    );

            Map<String, Object> generationConfig =
                    new HashMap<>();

            generationConfig.put(
                    "responseModalities",
                    List.of("IMAGE")
            );

            Map<String, Object> request =
                    new HashMap<>();

            request.put(
                    "contents",
                    List.of(contents)
            );

            request.put(
                    "generationConfig",
                    generationConfig
            );

            String response = restClient.post()
                    .uri(
                            "/v1/models/{model}:generateContent?key={key}",
                            model,
                            apiKey
                    )
                    .header(
                            HttpHeaders.CONTENT_TYPE,
                            MediaType.APPLICATION_JSON_VALUE
                    )
                    .body(request)
                    .retrieve()
                    .body(String.class);

            JsonNode root =
                    objectMapper.readTree(response);

            JsonNode parts =
                    root.path("candidates")
                            .path(0)
                            .path("content")
                            .path("parts");

            for (JsonNode part : parts) {

                JsonNode inlineData =
                        part.path("inlineData");

                if (!inlineData.isMissingNode()) {

                    String base64 =
                            inlineData
                                    .path("data")
                                    .asText();

                    String mimeType =
                            inlineData
                                    .path("mimeType")
                                    .asText(
                                            "image/png"
                                    );

                    return new ImageResult(
                            base64,
                            mimeType
                    );
                }
            }

            throw new RuntimeException(
                    "Gemini did not return image data. Response: "
                            + response
            );

        } catch (Exception e) {

            throw new RuntimeException(
                    "Image generation failed: "
                            + e.getMessage(),
                    e
            );
        }
    }

    public record ImageResult(
            String base64,
            String mimeType) {
    }
}