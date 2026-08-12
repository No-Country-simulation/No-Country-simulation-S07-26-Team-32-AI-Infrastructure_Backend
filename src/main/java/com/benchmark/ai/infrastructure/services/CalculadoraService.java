package com.benchmark.ai.infrastructure.services;

import com.benchmark.ai.infrastructure.models.CalculadoraMetrica;
import com.benchmark.ai.infrastructure.models.Usuario;
import com.benchmark.ai.infrastructure.repositories.CalculadoraMetricaRepository;
import com.benchmark.ai.infrastructure.repositories.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

@Service
public class CalculadoraService {

    private final CalculadoraMetricaRepository calculadoraRepository;
    private final UsuarioRepository usuarioRepository;

    @Autowired
    public CalculadoraService(CalculadoraMetricaRepository calculadoraRepository,
                               UsuarioRepository usuarioRepository) {
        this.calculadoraRepository = calculadoraRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public void registrarCalculo(String email, BigDecimal spend, BigDecimal idle, BigDecimal waste) throws Exception {

        Optional<Usuario> usuarioOpt = usuarioRepository.findByEmail(email);
        Usuario usuario;

        if (usuarioOpt.isPresent()) {
            usuario = usuarioOpt.get();
        } else {
            usuario = new Usuario();
            usuario.setEmail(email);
            usuario.setOrigen("ORGANICO_CALCULADORA");
            usuario = usuarioRepository.save(usuario);
        }

        CalculadoraMetrica metrica = new CalculadoraMetrica();
        metrica.setUsuario(usuario);
        metrica.setAnnualWaste(waste);
        metrica.setIdleCapacityPct(idle);

        calculadoraRepository.save(metrica);
    }
}
