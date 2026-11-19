package br.com.fiap.murilo561545.controller;

import br.com.fiap.murilo561545.dto.BairroDTO;
import br.com.fiap.murilo561545.dto.PainelItemDTO;
import br.com.fiap.murilo561545.service.BairroService;
import br.com.fiap.murilo561545.service.LeituraService;
import br.com.fiap.murilo561545.service.PainelService;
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

import java.util.List;

@Controller
@RequestMapping("/bairros")
public class BairroController {

    private final BairroService bairroService;
    private final PainelService painelService;

    public BairroController(BairroService bairroService, PainelService painelService) {
        this.bairroService = bairroService;
        this.painelService = painelService;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("bairros", bairroService.listar());
        return "bairros/lista";
    }

    @GetMapping("/novo")
    public String novo(Model model) {
        model.addAttribute("bairro", new BairroDTO());
        model.addAttribute("zonas", BairroService.ZONAS);
        return "bairros/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("bairro", bairroService.buscarPorId(id));
        model.addAttribute("zonas", BairroService.ZONAS);
        return "bairros/form";
    }

    @PostMapping("/salvar")
    public String salvar(@Valid @ModelAttribute("bairro") BairroDTO dto, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("zonas", BairroService.ZONAS);
            return "bairros/form";
        }
        try {
            bairroService.salvar(dto);
        } catch (IllegalArgumentException e) {
            model.addAttribute("zonas", BairroService.ZONAS);
            model.addAttribute("erro", e.getMessage());
            return "bairros/form";
        }
        redirect.addFlashAttribute("mensagem", "Bairro salvo com sucesso.");
        return "redirect:/bairros";
    }

    @PostMapping("/{id}/excluir")
    public String excluir(@PathVariable Long id, RedirectAttributes redirect) {
        try {
            bairroService.excluir(id);
            redirect.addFlashAttribute("mensagem", "Bairro excluído com sucesso.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/bairros";
    }

    @GetMapping("/{id}/painel")
    public String painel(@PathVariable Long id, Model model) {
        List<PainelItemDTO> itens = painelService.montarPainel(id);
        model.addAttribute("bairro", bairroService.buscarPorId(id));
        model.addAttribute("itens", itens);
        model.addAttribute("contagem", painelService.contarPorStatus(itens));
        model.addAttribute("limiar", LeituraService.LIMIAR_ALERTA);
        return "bairros/painel";
    }
}
