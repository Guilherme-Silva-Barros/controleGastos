package com.controleFinanceiro.financeiro.lancamento;


import com.controleFinanceiro.financeiro.categoria.Categoria;
import com.controleFinanceiro.financeiro.categoria.CategoriaRepository;
import com.controleFinanceiro.financeiro.usuario.Usuario;
import com.controleFinanceiro.financeiro.usuario.UsuarioRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;

@Controller
@RequestMapping("/lancamentos")
public class LancamentoController {
    private final LancamentoRepository lancamentoRepository;
    private final CategoriaRepository categoriaRepository;
    private final UsuarioRepository usuarioRepository;

    public LancamentoController(LancamentoRepository lancamentoRepository, CategoriaRepository categoriaRepository, UsuarioRepository usuarioRepositoryario) {
        this.lancamentoRepository = lancamentoRepository;
        this.categoriaRepository = categoriaRepository;
        this.usuarioRepository = usuarioRepositoryario;
    }
    @GetMapping
    String listar(@RequestParam(required = false) String mes, Model model) {
        YearMonth selecionado = mes == null || mes.isBlank() ? YearMonth.now() : YearMonth.parse(mes);
        model.addAttribute("mes", selecionado);
        model.addAttribute("hoje", LocalDate.now());
        model.addAttribute("lancamentos", lancamentoRepository.findAll().stream()
                .filter(l -> l.ocorreEm(selecionado))
                .sorted(Comparator.comparing(Lancamento::getData))
                .toList());
        model.addAttribute("categoria", categoriaRepository.findAll());
        return "lancamentos";
    }

    @PostMapping
    String criar(@RequestParam Tipo tipo, @RequestParam String descricao, @RequestParam BigDecimal valor,
                 @RequestParam LocalDate data, @RequestParam Repeticao repeticao,
                 @RequestParam(defaultValue = "1") int parcelas, @RequestParam FormaPagamento formaPagamento,
                 @RequestParam(required = false) Long categoriaId,
                 Principal principal, RedirectAttributes redirect) {
        String texto = descricao.strip();
        if (texto.isEmpty() || texto.length() > 100 || valor.signum() <= 0 || valor.scale() > 2) {
            redirect.addFlashAttribute("erro", "Informe a descrição e um valor maior que zero.");
        } else if (repeticao == Repeticao.PARCELADO && (tipo != Tipo.GASTO || parcelas < 2 || parcelas > 120)) {
            redirect.addFlashAttribute("erro", "Parcelado vale só para gastos, de 2 a 120 parcelas.");
        } else if (tipo == Tipo.GASTO && categoriaId == null) {
            redirect.addFlashAttribute("erro", "Escolha a categoria do gasto.");
        } else {
            Categoria categoria = tipo == Tipo.GASTO ? categoriaRepository.findById(categoriaId).orElseThrow() : null;
            lancamentoRepository.save(new Lancamento(tipo, texto, valor, data, repeticao, parcelas, formaPagamento,
                    categoria, usuarioRepository.findByEmail(principal.getName()).orElseThrow()));
        }
        return "redirect:/lancamentos?mes=" + YearMonth.from(data);
    }

    @PostMapping("/{id}/encerrar")
    String encerrar(@PathVariable Long id, @RequestParam String mes) {
        Lancamento l = lancamentoRepository.findById(id).orElseThrow();
        l.encerrarEm(YearMonth.parse(mes));
        lancamentoRepository.save(l);
        return "redirect:/lancamentos?mes=" + mes;
    }

    @PostMapping("/{id}/excluir")
    String excluir(@PathVariable Long id, @RequestParam String mes) {
        lancamentoRepository.deleteById(id);
        return "redirect:/lancamentos?mes=" + mes;
    }


}
