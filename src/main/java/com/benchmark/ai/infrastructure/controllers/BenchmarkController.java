package com.benchmark.ai.infrastructure.controllers;

import com.benchmark.ai.infrastructure.services.BenchmarkService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = {"http://localhost:4200", "http://localhost:5173", "http://localhost:3000"})
public class BenchmarkController {

    private final BenchmarkService benchmarkService;

    @Autowired
    public BenchmarkController(BenchmarkService benchmarkService) {
        this.benchmarkService = benchmarkService;
    }

    @PostMapping("/generate-pdf")
    public ResponseEntity<byte[]> generatePdf(@RequestBody Map<String, Object> payload) {
        try {
            // Genera el reporte en PDF
            byte[] pdfBytes = benchmarkService.generarIndustryReportPdf();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "benchmark-report.pdf");
            return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    @PostMapping("/contact")
    public ResponseEntity<?> contact(@RequestBody Map<String, String> payload) {
        String name = payload.get("name");
        String email = payload.get("email");
        String message = payload.get("message");

        System.out.println("Mensaje de contacto recibido:");
        System.out.println("Nombre: " + name);
        System.out.println("Email: " + email);
        System.out.println("Mensaje: " + message);

        return ResponseEntity.ok(Map.of("mensaje", "Mensaje recibido exitosamente"));
    }

    @PostMapping("/benchmark/submit")
    public ResponseEntity<?> submitBenchmark(@RequestBody Map<String, Object> request) {
        try {
            String email = (String) request.get("email");
            if (email == null || email.trim().isEmpty()) {
                email = "demo@aiinfra.com"; // Fallback para pruebas rápidas
            }

            @SuppressWarnings("unchecked")
            Map<String, String> respuestas = (Map<String, String>) request.get("respuestas");
            if (respuestas == null || respuestas.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("mensaje", "Respuestas requeridas"));
            }

            // Cálculo del score local para evitar fallas si no hay usuario en DB
            int score = 0;
            for (String val : respuestas.values()) {
                if ("c".equals(val)) score += 33;
                else if ("b".equals(val)) score += 20;
                else if ("a".equals(val)) score += 10;
            }
            score = Math.min(score, 100);
            String nivel = score >= 80 ? "Advanced" : (score >= 50 ? "Intermediate" : "Beginner");
            int posicion = Math.max(1, 100 - score);

            return ResponseEntity.ok(Map.of(
                    "mensaje", "Benchmark procesado con éxito",
                    "score", score,
                    "nivelMadurez", nivel,
                    "posicionIndustria", posicion
            ));
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(Map.of(
                    "mensaje", "Error procesando benchmark: " + e.getMessage()
            ));
        }
    }
}
