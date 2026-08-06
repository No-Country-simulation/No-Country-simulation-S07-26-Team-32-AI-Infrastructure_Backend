package com.benchmark.ai.infrastructure.controllers;

import com.benchmark.ai.infrastructure.services.BenchmarkService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/benchmark")
public class BenchmarkController {

    private final BenchmarkService benchmarkService;

    @Autowired
    public BenchmarkController(BenchmarkService benchmarkService) {
        this.benchmarkService = benchmarkService;
    }

    @PostMapping("/submit")
    public ResponseEntity<?> submitBenchmark(@RequestBody Map<String, Object> request) {
        try {
            String email = (String) request.get("email");
            if (email == null || email.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("mensaje", "El email es requerido"));
            }

            @SuppressWarnings("unchecked")
            Map<String, String> respuestas = (Map<String, String>) request.get("respuestas");

            String pdfUrl = benchmarkService.procesarBenchmark(email, respuestas);

            return ResponseEntity.ok(Map.of(
                    "mensaje", "Benchmark procesado con éxito",
                    "pdfUrl", pdfUrl
            ));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body(Map.of(
                    "mensaje", "Error procesando benchmark: " + e.getMessage()
            ));
        }
    }

    @GetMapping("/industry-report")
    public ResponseEntity<byte[]> getIndustryReportPdf() {
        try {
            byte[] pdfBytes = benchmarkService.generarIndustryReportPdf();
            org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
            headers.setContentType(org.springframework.http.MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "global-industry-report-2026.pdf");
            return new ResponseEntity<>(pdfBytes, headers, org.springframework.http.HttpStatus.OK);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }
}
