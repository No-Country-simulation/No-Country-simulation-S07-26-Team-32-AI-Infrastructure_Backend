package com.benchmark.ai.infrastructure.models;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "calculadora_metricas")
public class CalculadoraMetrica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "calculo_id")
    private Integer calculoId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", referencedColumnName = "usuario_id")
    private Usuario usuario;

    @Column(name = "annual_waste", precision = 12, scale = 2)
    private BigDecimal annualWaste;

    @Column(name = "idle_capacity_pct", precision = 5, scale = 2)
    private BigDecimal idleCapacityPct;

    @Column(name = "power_usage_pue", precision = 4, scale = 2)
    private BigDecimal powerUsagePue;

    @Column(name = "fecha_calculo")
    private LocalDateTime fechaCalculo = LocalDateTime.now();

    public CalculadoraMetrica() {
    }


    public Integer getCalculoId() {
        return calculoId;
    }

    public void setCalculoId(Integer calculoId) {
        this.calculoId = calculoId;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public BigDecimal getAnnualWaste() {
        return annualWaste;
    }

    public void setAnnualWaste(BigDecimal annualWaste) {
        this.annualWaste = annualWaste;
    }

    public BigDecimal getIdleCapacityPct() {
        return idleCapacityPct;
    }

    public void setIdleCapacityPct(BigDecimal idleCapacityPct) {
        this.idleCapacityPct = idleCapacityPct;
    }

    public BigDecimal getPowerUsagePue() {
        return powerUsagePue;
    }

    public void setPowerUsagePue(BigDecimal powerUsagePue) {
        this.powerUsagePue = powerUsagePue;
    }

    public LocalDateTime getFechaCalculo() {
        return fechaCalculo;
    }

    public void setFechaCalculo(LocalDateTime fechaCalculo) {
        this.fechaCalculo = fechaCalculo;
    }
}
