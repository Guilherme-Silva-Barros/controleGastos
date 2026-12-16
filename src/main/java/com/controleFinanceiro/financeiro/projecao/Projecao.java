package com.controleFinanceiro.financeiro.projecao;

import com.controleFinanceiro.financeiro.lancamento.Lancamento;
import com.controleFinanceiro.financeiro.lancamento.Repeticao;
import com.controleFinanceiro.financeiro.lancamento.Tipo;
import com.controleFinanceiro.financeiro.painel.ResumoMensal;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public final class  Projecao {
    public record Mes(YearMonth mes, BigDecimal renda, BigDecimal gastos, BigDecimal saldo, BigDecimal acumulado) {}
    private Projecao() {}

    public static BigDecimal mediaVariaveis(List<Lancamento> lancamentos, YearMonth atual) {
        BigDecimal total = BigDecimal.ZERO;
        int meses = 0;
        for (int i = 1; i <= 3; i++) {
            YearMonth mes = atual.minusMonths(i);
            List<Lancamento> variaveis = lancamentos.stream()
                    .filter(l -> l.getTipo() == Tipo.GASTO && l.getRepeticao() == Repeticao.UNICO && l.ocorreEm(mes))
                    .toList();
            if (variaveis.isEmpty()) continue;
            for (Lancamento l : variaveis) total = total.add(l.valorEm(mes));
            meses++;
        }
        return meses == 0 ? BigDecimal.ZERO : total.divide(BigDecimal.valueOf(meses), 2, RoundingMode.HALF_UP);
    }
    public static List<Mes> calcular(List<Lancamento> lancamentos, YearMonth atual,
                                     BigDecimal saldoInicial, BigDecimal estimativa) {
        List<Mes> resultado = new ArrayList<>();
        BigDecimal acumulado = saldoInicial;
        for (int i = 1; i <= 6; i++) {
            YearMonth mes = atual.plusMonths(i);
            ResumoMensal resumo = ResumoMensal.de(lancamentos, mes);
            BigDecimal gastos = resumo.gastos().add(estimativa);
            BigDecimal saldo = resumo.renda().subtract(gastos);
            acumulado = acumulado.add(saldo);
            resultado.add(new Mes(mes, resumo.renda(), gastos, saldo, acumulado));
        }
        return resultado;
    }


}
