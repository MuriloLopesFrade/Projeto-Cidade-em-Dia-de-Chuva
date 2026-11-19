package br.com.fiap.murilo561545.service;

import br.com.fiap.murilo561545.domain.Leitura;
import br.com.fiap.murilo561545.domain.Trecho;
import br.com.fiap.murilo561545.dto.PainelItemDTO;
import br.com.fiap.murilo561545.repository.LeituraRepository;
import br.com.fiap.murilo561545.repository.TrechoRepository;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class PainelService {

    private static final List<String> STATUS = List.of("NORMAL", "ATENCAO", "ALERTA");

    private final BairroService bairroService;
    private final TrechoRepository trechoRepository;
    private final LeituraRepository leituraRepository;

    public PainelService(BairroService bairroService,
                         TrechoRepository trechoRepository,
                         LeituraRepository leituraRepository) {
        this.bairroService = bairroService;
        this.trechoRepository = trechoRepository;
        this.leituraRepository = leituraRepository;
    }

    public List<PainelItemDTO> montarPainel(Long bairroId) {
        bairroService.buscarEntidade(bairroId);
        return trechoRepository.findByBairroIdOrderByLogradouroAsc(bairroId)
                .stream()
                .map(this::montarItem)
                .toList();
    }

    // Quantidade de trechos em cada status (trechos sem leitura não entram na contagem)
    public Map<String, Long> contarPorStatus(List<PainelItemDTO> itens) {
        Map<String, Long> contagem = new LinkedHashMap<>();
        STATUS.forEach(status -> contagem.put(status,
                itens.stream()
                        .filter(item -> status.equals(item.getUltimoStatus()))
                        .count()));
        return contagem;
    }

    private PainelItemDTO montarItem(Trecho trecho) {
        Optional<Leitura> ultima = leituraRepository.findFirstByTrechoIdOrderByDataHoraDesc(trecho.getId());
        return new PainelItemDTO(
                trecho.getLogradouro(),
                trecho.getTipoCalcada(),
                trecho.getAltitude(),
                ultima.map(Leitura::getLaminaCm).orElse(null),
                ultima.map(Leitura::getStatus).orElse(null));
    }
}
