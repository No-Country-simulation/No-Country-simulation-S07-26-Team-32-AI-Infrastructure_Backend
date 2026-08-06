package com.benchmark.ai.infrastructure.controllers;

import com.benchmark.ai.infrastructure.models.BenchmarkRespuesta;
import com.benchmark.ai.infrastructure.models.CalculadoraMetrica;
import com.benchmark.ai.infrastructure.models.DashboardDTO;
import com.benchmark.ai.infrastructure.models.Usuario;
import com.benchmark.ai.infrastructure.repositories.BenchmarkRespuestaRepository;
import com.benchmark.ai.infrastructure.repositories.CalculadoraMetricaRepository;
import com.benchmark.ai.infrastructure.repositories.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final UsuarioRepository usuarioRepository;
    private final BenchmarkRespuestaRepository benchmarkRespuestaRepository;
    private final CalculadoraMetricaRepository calculadoraMetricaRepository;
    private final Random random = new Random();

    @Autowired
    public DashboardController(UsuarioRepository usuarioRepository,
                               BenchmarkRespuestaRepository benchmarkRespuestaRepository,
                               CalculadoraMetricaRepository calculadoraMetricaRepository) {
        this.usuarioRepository = usuarioRepository;
        this.benchmarkRespuestaRepository = benchmarkRespuestaRepository;
        this.calculadoraMetricaRepository = calculadoraMetricaRepository;
    }

    @GetMapping("/{usuarioId}")
    public ResponseEntity<?> getDashboardData(@PathVariable Integer usuarioId) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findById(usuarioId);
        if (usuarioOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("Usuario no encontrado");
        }

        Usuario usuario = usuarioOpt.get();
        DashboardDTO dto = new DashboardDTO();
        dto.setEmail(usuario.getEmail());


        List<BenchmarkRespuesta> benchmarks = benchmarkRespuestaRepository.findByUsuarioUsuarioId(usuarioId);
        if (!benchmarks.isEmpty()) {
            BenchmarkRespuesta b = benchmarks.get(0);
            dto.setScoreEficiencia(b.getScoreEficiencia());
            dto.setPosicionIndustria(b.getPosicionIndustria() != null ? b.getPosicionIndustria() : 18);
            dto.setNivelMadurez(b.getNivelMadurez());
            dto.setPdfUrl(b.getPdfUrl());
        } else {
            // Valores por defecto consistentes para la demo
            dto.setScoreEficiencia(63);
            dto.setPosicionIndustria(37);
            dto.setNivelMadurez("Intermedio");
            dto.setPdfUrl("");
        }

        List<CalculadoraMetrica> calculadoras = calculadoraMetricaRepository.findByUsuarioUsuarioId(usuarioId);
        if (!calculadoras.isEmpty()) {
            CalculadoraMetrica c = calculadoras.get(0);
            dto.setAnnualWaste(c.getAnnualWaste());
            dto.setIdleCapacityPct(c.getIdleCapacityPct());
            dto.setPowerUsagePue(c.getPowerUsagePue() != null ? c.getPowerUsagePue() : BigDecimal.valueOf(1.42));
        } else {

            dto.setAnnualWaste(BigDecimal.valueOf(2.45));
            dto.setIdleCapacityPct(BigDecimal.valueOf(38.00));
            dto.setPowerUsagePue(BigDecimal.valueOf(1.42));
        }

        return ResponseEntity.ok(dto);
    }
}
