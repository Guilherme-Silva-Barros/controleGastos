package com.controleFinanceiro.financeiro.projecao;

import com.controleFinanceiro.financeiro.lancamento.LancamentoRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.time.YearMonth;

@Controller
public class ProjecaoController {
    private final LancamentoRepository lancamentoRepository;

    public ProjecaoController(LancamentoRepository lancamentoRepository) {
        this.lancamentoRepository = lancamentoRepository;
    }

    @GetMapping("/projecao")
    String projecao(@RequestParam(required = false) BigDecimal saldoInicial,
                    @RequestParam(required = false) BigDecimal estimativa, Model model) {
        var lancamentos = lancamentoRepository.findAll();
        YearMonth atual = YearMonth.now();
        if (saldoInicial == null) saldoInicial = BigDecimal.ZERO;
        if (estimativa == null) estimativa = Projecao.mediaVariaveis(lancamentos, atual);
        model.addAttribute("saldoInicial", saldoInicial);
        model.addAttribute("estimativa", estimativa);
        model.addAttribute("meses", Projecao.calcular(lancamentos, atual, saldoInicial, estimativa));
        return "projecao";
    }

}
