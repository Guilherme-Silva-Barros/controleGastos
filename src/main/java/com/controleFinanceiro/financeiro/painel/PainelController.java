package com.controleFinanceiro.financeiro.painel;

import com.controleFinanceiro.financeiro.lancamento.LancamentoRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.YearMonth;

@Controller
public class PainelController {

    private final LancamentoRepository lancamentoRepository;
    public PainelController(LancamentoRepository lancamentoRepository) {
        this.lancamentoRepository = lancamentoRepository;
    }
    @GetMapping("/painel")
    String painel(@RequestParam(required = false) String mes, Model model) {
        YearMonth selecionado = mes == null || mes.isBlank() ? YearMonth.now() : YearMonth.parse(mes);
        model.addAttribute("mes", selecionado);
        model.addAttribute("resumo", ResumoMensal.de(lancamentoRepository.findAll(), selecionado));
        return "painel";
    }
}
