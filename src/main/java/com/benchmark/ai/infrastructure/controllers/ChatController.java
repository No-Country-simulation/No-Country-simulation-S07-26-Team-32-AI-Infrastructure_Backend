package com.benchmark.ai.infrastructure.controllers;

import com.benchmark.ai.infrastructure.services.GeminiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "http://localhost:4200")
public class ChatController {

    private final GeminiService geminiService;

    @Autowired
    public ChatController(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    @PostMapping("/ask")
    public Map<String, String> askGemini(@RequestBody Map<String, String> payload) {
        String message = payload.get("message");
        if (message == null || message.trim().isEmpty()) {
            Map<String, String> error = new HashMap<>();
            error.put("response", "El mensaje no puede estar vacío.");
            return error;
        }

        // Add a system prompt context to the user's message
        String promptContext = "You are an AI assistant for a platform called 'AI Infrastructure Benchmark' that helps users evaluate their data center efficiency and costs. " +
                "Answer the user's question politely and concisely. User question: " + message;

        String aiResponse;
        try {
            aiResponse = geminiService.generateText(promptContext);
        } catch (Exception e) {
            System.err.println("Chat Gemini API Error: " + e.getMessage());
            aiResponse = "Mis circuitos están un poco ocupados en este momento. Por favor, intenta de nuevo en unos minutos.";
        }

        Map<String, String> result = new HashMap<>();
        result.put("response", aiResponse);
        return result;
    }
}
