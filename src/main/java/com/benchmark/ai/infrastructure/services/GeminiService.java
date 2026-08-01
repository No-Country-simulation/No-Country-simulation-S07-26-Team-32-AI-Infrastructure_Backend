package com.benchmark.ai.infrastructure.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class GeminiService {

    @Value("${gemini.api.url}")
    private String geminiApiUrl;

    @Value("${gemini.api.key}")
    private String geminiApiKey;

    private final RestTemplate restTemplate;

    public GeminiService() {
        this.restTemplate = new RestTemplate();
    }

    /**
     * Genera texto usando la API de Gemini.
     * Este método se utilizará para redactar los PDFs y conectar el avatar de ayuda.
     */
    public String generateText(String prompt) {
        String url = geminiApiUrl + "?key=" + geminiApiKey;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // Estructura del body requerida por la API de Gemini (v1beta)
        Map<String, Object> requestBody = new HashMap<>();
        Map<String, Object> contents = new HashMap<>();
        Map<String, Object> parts = new HashMap<>();
        
        parts.put("text", prompt);
        contents.put("parts", List.of(parts));
        requestBody.put("contents", List.of(contents));

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);
            // La respuesta de Gemini tiene una estructura compleja, esto es un extracto básico
            // En el futuro procesaremos la respuesta detallada para obtener el texto
            return response.getBody() != null ? response.getBody().toString() : "Error: Respuesta vacía";
        } catch (Exception e) {
            e.printStackTrace();
            return "Error al comunicarse con Gemini: " + e.getMessage();
        }
    }
}
