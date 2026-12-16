package com.controleFinanceiro.financeiro;

import com.controleFinanceiro.financeiro.lancamento.FormaPagamento;
import com.controleFinanceiro.financeiro.lancamento.Lancamento;
import com.controleFinanceiro.financeiro.lancamento.Repeticao;
import com.controleFinanceiro.financeiro.lancamento.Tipo;
import com.controleFinanceiro.financeiro.meta.Meta;
import com.controleFinanceiro.financeiro.painel.ResumoMensal;
import com.controleFinanceiro.financeiro.projecao.Projecao;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@ActiveProfiles("test")
class FinanceiroApplicationTests {

	@Test
	void ultimaParcelaAbsorveOsCentavos() {
		var compra = new Lancamento(Tipo.GASTO, "TV", new BigDecimal("100.00"), LocalDate.of(2026, 12, 10),
				Repeticao.PARCELADO, 3, FormaPagamento.CREDITO, null, null);

		assertEquals(new BigDecimal("33.33"), compra.valorEm(YearMonth.of(2026, 12)));
		assertEquals(new BigDecimal("33.34"), compra.valorEm(YearMonth.of(2027, 2)));
		assertEquals(BigDecimal.ZERO, compra.valorEm(YearMonth.of(2027, 3)));
	}

	@Test
	void rendaFixaEntraNoSaldoDoMesSeguinte() {
		var renda = new Lancamento(Tipo.RENDA, "Salário", new BigDecimal("1000.00"), LocalDate.of(2026, 12, 5),
				Repeticao.FIXO, 1, FormaPagamento.PIX, null, null);

		var resumo = ResumoMensal.de(List.of(renda), YearMonth.of(2027, 1));

		assertEquals(new BigDecimal("1000.00"), resumo.saldo());
		assertEquals(0, resumo.categoria().size());
	}
	@Test
	void acumulaSeisMesesDescontandoAEstimativa() {
		var salario = new Lancamento(Tipo.RENDA, "Salário", new BigDecimal("1000.00"), LocalDate.of(2026, 12, 5),
				Repeticao.FIXO, 1, FormaPagamento.PIX, null, null);

		var meses = Projecao.calcular(List.of(salario), YearMonth.of(2026, 12),
				BigDecimal.ZERO, new BigDecimal("400.00"));

		assertEquals(6, meses.size());
		assertEquals(new BigDecimal("3600.00"), meses.get(5).acumulado());
	}
	@Test
	void dividePeloRestanteAteOPrazo() {
		var meta = new Meta("Viagem", new BigDecimal("3000.00"), new BigDecimal("600.00"), LocalDate.of(2027, 6, 15));

		assertEquals(new BigDecimal("400.00"), meta.porMes(YearMonth.of(2026, 12)));
		assertEquals(20, meta.percentual());
	}

}
