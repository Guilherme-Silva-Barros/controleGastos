package com.controleFinanceiro.financeiro.categoria;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CategoriaController {

    private final CategoriaRepository repo;
    public CategoriaController(CategoriaRepository repo) {
        this.repo = repo;
    }
    @GetMapping("/")
    String inicio() {
        return "redirect:/painel";
    }
    @GetMapping("/categoria")
    String listar(Model model) {
        model.addAttribute("categoria", repo.findAllByOrderByNome());
        return "categoria";
    }

    @PostMapping("/categoria")
    String criar(@RequestParam String nome, RedirectAttributes redirect) {
        String limpo = nome.strip();
        if (limpo.isEmpty() || limpo.length() > 60) {
            redirect.addFlashAttribute("erro", "Informe um nome com até 60 caracteres.");
        } else if (repo.existsByNomeIgnoreCase(limpo)) {
            redirect.addFlashAttribute("erro", "Essa categoria já existe.");
        } else {
            repo.save(new Categoria(limpo));
        }
        return "redirect:/categoria";
    }
    @PostMapping("/categoria/{id}/excluir")
    String excluir(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            repo.deleteById(id);
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            redirect.addFlashAttribute("erro", "Categoria em uso por lançamentos.");
        }
        return "redirect:/categoria";
    }
}
