package com.controleFinanceiro.financeiro.meta;

import com.controleFinanceiro.financeiro.lancamento.LancamentoRepository;
import com.controleFinanceiro.financeiro.projecao.Projecao;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static org.apache.el.lang.ELArithmetic.divide;

@Controller
@RequestMapping("/metas")
public class MetaController {

    private final MetaRepository repo;
    private final LancamentoRepository prazo;
    public MetaController(MetaRepository repo, LancamentoRepository prazo) {
        this.repo = repo;
        this.prazo = prazo;
    }

    @GetMapping
    String listar(Model model){
        YearMonth hoje = YearMonth.now();
        List<Meta> metas = repo.findAllByOrderByPrazo();

        var lancamentos = prazo.findAll();
        var meses = Projecao.calcular(lancamentos, hoje, BigDecimal.ZERO, Projecao.mediaVariaveis(lancamentos, hoje));
        BigDecimal sobra = meses.stream().map(Projecao.Mes::saldo).reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(meses.size()), 2, RoundingMode.HALF_UP);
        BigDecimal gastoMedio = meses.stream().map(Projecao.Mes::gastos).reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(meses.size()), 2, RoundingMode.HALF_UP);
        BigDecimal necessario = metas.stream().map(m -> m.porMes(hoje)).reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("metas", metas);
        model.addAttribute("hoje", hoje);
        model.addAttribute("sobra", sobra);
        model.addAttribute("necessario", necessario);
        model.addAttribute("cabe", sobra.compareTo(necessario) >= 0);
        model.addAttribute("reserva", gastoMedio.multiply(BigDecimal.valueOf(6)));
        return "metas";
    }
    @PostMapping
    String criar(@RequestParam String nome, @RequestParam BigDecimal valorAlvo,
                 @RequestParam(required = false) BigDecimal valorGuardado,
                 @RequestParam LocalDate prazo, RedirectAttributes redirect) {
        BigDecimal guardado = valorGuardado == null ? BigDecimal.ZERO : valorGuardado;
        String texto = nome.strip();
        if (texto.isEmpty() || texto.length() > 80 || valorAlvo.signum() <= 0 || guardado.signum() < 0
                || !prazo.isAfter(LocalDate.now())) {
            redirect.addFlashAttribute("erro", "Informe nome, valor maior que zero e um prazo futuro.");
        } else {
            repo.save(new Meta(texto, valorAlvo, guardado, prazo));
        }
        return "redirect:/metas";
    }

    @PostMapping("/{id}/guardar")
    String guardar(@PathVariable Long id, @RequestParam BigDecimal valor, RedirectAttributes redirect) {
        if (valor.signum() <= 0) {
            redirect.addFlashAttribute("erro", "Informe um valor maior que zero.");
        } else {
            Meta meta = repo.findById(id).orElseThrow();
            meta.guardar(valor);
            repo.save(meta);
        }
        return "redirect:/metas";
    }
    @PostMapping("/{id}/excluir")
    String excluir(@PathVariable Long id) {
        repo.deleteById(id);
        return "redirect:/metas";
    }
}
