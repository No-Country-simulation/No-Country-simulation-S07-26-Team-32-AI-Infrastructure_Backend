package com.benchmark.ai.infrastructure.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:5173", "http://localhost:3000"})
public class CalculadoraController {

    @PostMapping("/calculate")
    public ResponseEntity<?> calculate(@RequestBody Map<String, Object> payload) {
        try {
            double a = Double.parseDouble(payload.get("a").toString());
            double b = Double.parseDouble(payload.get("b").toString());
            // Simulación simple: si a es spend y b es idle %, el desperdicio estimado es a * (b/100)
            double result = a * (b / 100.0);
            return ResponseEntity.ok(Map.of("result", result));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Valores de entrada inválidos"));
        }
    }
}
