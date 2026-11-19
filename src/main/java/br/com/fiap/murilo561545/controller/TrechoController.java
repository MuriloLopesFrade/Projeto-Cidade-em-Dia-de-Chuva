package br.com.fiap.murilo561545.controller;

import br.com.fiap.murilo561545.dto.TrechoDTO;
import br.com.fiap.murilo561545.service.BairroService;
import br.com.fiap.murilo561545.service.TrechoService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/trechos")
public class TrechoController {

    private final TrechoService trechoService;
    private final BairroService bairroService;

    public TrechoController(TrechoService trechoService, BairroService bairroService) {
        this.trechoService = trechoService;
        this.bairroService = bairroService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("trechos", trechoService.listar());
        return "trechos/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("trecho", new TrechoDTO());
        carregarOpcoes(model);
        return "trechos/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("trecho", trechoService.buscarPorId(id));
        carregarOpcoes(model);
        return "trechos/form";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("trecho") TrechoDTO dto, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            carregarOpcoes(model);
            return "trechos/form";
        }
        try {
            trechoService.salvar(dto);
        } catch (IllegalArgumentException e) {
            carregarOpcoes(model);
            model.addAttribute("erro", e.getMessage());
            return "trechos/form";
        }
        redirect.addFlashAttribute("mensagem", "Trecho salvo com sucesso.");
        return "redirect:/trechos";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            trechoService.excluir(id);
            redirect.addFlashAttribute("mensagem", "Trecho excluído com sucesso.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/trechos";
    }

    private void carregarOpcoes(Model model) {
        model.addAttribute("bairros", bairroService.listar());
        model.addAttribute("tiposCalcada", TrechoService.TIPOS_CALCADA);
    }
}
