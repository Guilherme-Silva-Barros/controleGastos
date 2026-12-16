package com.controleFinanceiro.financeiro.painel;

import com.controleFinanceiro.financeiro.lancamento.Lancamento;
import com.controleFinanceiro.financeiro.lancamento.Tipo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public record ResumoMensal(
        BigDecimal renda,
        BigDecimal gastos,
        BigDecimal saldo,
        List<Fatia> categoria) {

    public record Fatia(String nome, BigDecimal valor, int percentual) {
    }

    public static ResumoMensal de(List<Lancamento> lancamentos, YearMonth mes) {
        BigDecimal renda = BigDecimal.ZERO;
        BigDecimal gastos = BigDecimal.ZERO;
        Map<String, BigDecimal> porCategoria = new HashMap<>();

        for (Lancamento l : lancamentos) {
            if (!l.ocorreEm(mes)) continue;
            BigDecimal valor = l.valorEm(mes);
            if (l.getTipo() == Tipo.RENDA) {
                renda = renda.add(valor);
            } else {
                gastos = gastos.add(valor);
                porCategoria.merge(l.getCategoria().getNome(), valor, BigDecimal::add);
            }
        }
        BigDecimal total = gastos;
        List<Fatia> fatias = porCategoria.entrySet().stream()
                .map(e -> new Fatia(e.getKey(), e.getValue(), e.getValue()
                        .multiply(BigDecimal.valueOf(100))
                        .divide(total, 0, RoundingMode.HALF_UP).intValue()))
                .sorted(Comparator.comparing(Fatia::valor).reversed())
                .toList();

        return new ResumoMensal(renda, gastos, renda.subtract(gastos), fatias);
    }
}
