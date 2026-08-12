package com.benchmark.ai.infrastructure.repositories;

import com.benchmark.ai.infrastructure.models.BenchmarkRespuesta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BenchmarkRespuestaRepository extends JpaRepository<BenchmarkRespuesta, Integer> {

    List<BenchmarkRespuesta> findByUsuarioUsuarioId(Integer usuarioId);
}
