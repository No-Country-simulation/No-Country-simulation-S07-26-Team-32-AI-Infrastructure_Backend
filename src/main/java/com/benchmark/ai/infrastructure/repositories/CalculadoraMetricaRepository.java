package com.benchmark.ai.infrastructure.repositories;

import com.benchmark.ai.infrastructure.models.CalculadoraMetrica;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CalculadoraMetricaRepository extends JpaRepository<CalculadoraMetrica, Integer> {

    List<CalculadoraMetrica> findByUsuarioUsuarioId(Integer usuarioId);
}
