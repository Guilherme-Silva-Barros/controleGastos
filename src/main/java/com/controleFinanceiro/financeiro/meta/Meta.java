package com.controleFinanceiro.financeiro.meta;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;

@Entity
public class Meta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nome;
    private BigDecimal valorAlvo;
    private BigDecimal valorGuardado;
    private LocalDate prazo;

    protected Meta() {}

    public Meta(String nome, BigDecimal valorAlvo, BigDecimal valorGuardado, LocalDate prazo) {
        this.nome = nome;
        this.valorAlvo = valorAlvo;
        this.valorGuardado = valorGuardado;
        this.prazo = prazo;
    }
    public void guardar(BigDecimal valor) {
        this.valorGuardado = valorGuardado.add(valor);
    }

    public boolean concluida() {
        return valorGuardado.compareTo(valorAlvo) >= 0;
    }
    public int percentual() {
        return Math.min(100, valorGuardado.multiply(BigDecimal.valueOf(100))
                .divide(valorAlvo, 0, RoundingMode.DOWN).intValue());
    }

    public BigDecimal porMes(YearMonth hoje) {
        if (concluida()) return BigDecimal.ZERO;
        long meses = Math.max(1, ChronoUnit.MONTHS.between(hoje, YearMonth.from(prazo)));
        return valorAlvo.subtract(valorGuardado).divide(BigDecimal.valueOf(meses), 2, RoundingMode.CEILING);
    }
    public Long getId() { return id; }

    public String getNome() {
        return nome;
    }

    public BigDecimal getValorAlvo() {
        return valorAlvo;
    }

    public BigDecimal getValorGuardado() {
        return valorGuardado;
    }

    public LocalDate getPrazo() {
        return prazo;
    }
}
