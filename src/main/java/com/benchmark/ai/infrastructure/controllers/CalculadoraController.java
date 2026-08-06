package com.benchmark.ai.infrastructure.controllers;

import com.benchmark.ai.infrastructure.services.CalculadoraService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/calculadora")
public class CalculadoraController {

    private final CalculadoraService calculadoraService;

    @Autowired
    public CalculadoraController(CalculadoraService calculadoraService) {
        this.calculadoraService = calculadoraService;
    }

    @PostMapping("/guardar")
    public ResponseEntity<?> guardarCalculo(@RequestBody Map<String, Object> request) {
        try {
            String email = (String) request.get("email");

            // Usamos BigDecimal para evitar problemas de precisión en BD
            BigDecimal spend = new BigDecimal(request.get("spend").toString());
            BigDecimal idle = new BigDecimal(request.get("idle").toString());
            BigDecimal waste = new BigDecimal(request.get("waste").toString());

            if (email == null || email.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("mensaje", "El email es requerido"));
            }

            calculadoraService.registrarCalculo(email, spend, idle, waste);

            return ResponseEntity.ok(Map.of(
                    "mensaje", "Cálculo registrado exitosamente en el funnel"
            ));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(Map.of(
                    "mensaje", "Error guardando cálculo: " + e.getMessage()
            ));
        }
    }
}
