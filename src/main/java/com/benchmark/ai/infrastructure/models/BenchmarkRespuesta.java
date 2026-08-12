package com.benchmark.ai.infrastructure.models;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "benchmark_respuestas")
public class BenchmarkRespuesta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "benchmark_id")
    private Integer benchmarkId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", referencedColumnName = "usuario_id")
    private Usuario usuario;

    @Column(name = "nivel_madurez", length = 50)
    private String nivelMadurez;

    @Column(name = "score_eficiencia")
    private Integer scoreEficiencia;

    @Column(name = "posicion_industria")
    private Integer posicionIndustria;

    @Column(name = "pdf_url", length = 500)
    private String pdfUrl;

    @Column(name = "fecha_evaluacion")
    private LocalDateTime fechaEvaluacion = LocalDateTime.now();

    public BenchmarkRespuesta() {
    }


    public Integer getBenchmarkId() {
        return benchmarkId;
    }

    public void setBenchmarkId(Integer benchmarkId) {
        this.benchmarkId = benchmarkId;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public String getNivelMadurez() {
        return nivelMadurez;
    }

    public void setNivelMadurez(String nivelMadurez) {
        this.nivelMadurez = nivelMadurez;
    }

    public Integer getScoreEficiencia() {
        return scoreEficiencia;
    }

    public void setScoreEficiencia(Integer scoreEficiencia) {
        this.scoreEficiencia = scoreEficiencia;
    }

    public Integer getPosicionIndustria() {
        return posicionIndustria;
    }

    public void setPosicionIndustria(Integer posicionIndustria) {
        this.posicionIndustria = posicionIndustria;
    }

    public String getPdfUrl() {
        return pdfUrl;
    }

    public void setPdfUrl(String pdfUrl) {
        this.pdfUrl = pdfUrl;
    }

    public LocalDateTime getFechaEvaluacion() {
        return fechaEvaluacion;
    }

    public void setFechaEvaluacion(LocalDateTime fechaEvaluacion) {
        this.fechaEvaluacion = fechaEvaluacion;
    }
}
