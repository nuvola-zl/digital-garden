package com.garden.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.garden.config.GardenProperties;
import com.garden.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Component
@RequiredArgsConstructor
public class AiClient {

    private final GardenProperties properties;
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public String chat(String systemPrompt, String userContent) {
        if (properties.getAi().getApiKey() == null || properties.getAi().getApiKey().isBlank()) {
            throw new BusinessException(503, "未配置 AI_API_KEY，请在环境变量或 application-dev.yml 中设置");
        }

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", properties.getAi().getChatModel());
        body.put("temperature", 0.7);
        body.put("messages", List.of(
                Map.of("role", "system", "content", systemPrompt),
                Map.of("role", "user", "content", userContent)
        ));

        HttpHeaders headers = authHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<JsonNode> response = restTemplate.exchange(
                properties.getAi().getBaseUrl() + "/chat/completions",
                HttpMethod.POST,
                new HttpEntity<>(body, headers),
                JsonNode.class
        );

        JsonNode root = response.getBody();
        if (root == null || !root.has("choices")) {
            throw new BusinessException("AI 响应异常");
        }
        return root.path("choices").path(0).path("message").path("content").asText("");
    }

    public List<Float> embed(String text) {
        if (properties.getAi().getApiKey() == null || properties.getAi().getApiKey().isBlank()) {
            return Collections.emptyList();
        }

        Map<String, Object> body = Map.of(
                "model", properties.getAi().getEmbeddingModel(),
                "input", text
        );

        HttpHeaders headers = authHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<JsonNode> response = restTemplate.exchange(
                properties.getAi().getBaseUrl() + "/embeddings",
                HttpMethod.POST,
                new HttpEntity<>(body, headers),
                JsonNode.class
        );

        JsonNode root = response.getBody();
        if (root == null) {
            return Collections.emptyList();
        }
        JsonNode embedding = root.path("data").path(0).path("embedding");
        List<Float> result = new ArrayList<>();
        embedding.forEach(n -> result.add((float) n.asDouble()));
        return result;
    }

    private HttpHeaders authHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(properties.getAi().getApiKey());
        return headers;
    }
}
