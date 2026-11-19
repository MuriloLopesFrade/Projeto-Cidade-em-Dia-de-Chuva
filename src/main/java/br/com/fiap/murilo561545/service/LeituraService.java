package br.com.fiap.murilo561545.service;

import br.com.fiap.murilo561545.domain.Leitura;
import br.com.fiap.murilo561545.domain.Trecho;
import br.com.fiap.murilo561545.dto.LeituraDTO;
import br.com.fiap.murilo561545.mapper.LeituraMapper;
import br.com.fiap.murilo561545.repository.LeituraRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class LeituraService {

    // P2: L = 10 + 2 * (1682082 % 4) = 14 cm  (atenção a partir de L/2 = 7 cm)
    public static final int LIMIAR_ALERTA = 14;

    private final LeituraRepository leituraRepository;
    private final LeituraMapper leituraMapper;
    private final TrechoService trechoService;

    public LeituraService(LeituraRepository leituraRepository,
                          LeituraMapper leituraMapper,
                          TrechoService trechoService) {
        this.leituraRepository = leituraRepository;
        this.leituraMapper = leituraMapper;
        this.trechoService = trechoService;
    }

    // Da mais recente para a mais antiga
    public List<LeituraDTO> listar() {
        return leituraRepository.findAllByOrderByDataHoraDesc()
                .stream()
                .map(leituraMapper::toDTO)
                .toList();
    }

    public LeituraDTO buscarPorId(Long id) {
        return leituraMapper.toDTO(buscarEntidade(id));
    }

    public Leitura buscarEntidade(Long id) {
        return leituraRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Leitura não encontrada (id " + id + ")."));
    }

    @Transactional
    public LeituraDTO salvar(LeituraDTO dto) {
        if (dto.getId() != null) {
            buscarEntidade(dto.getId()); // alteração: garante que a leitura existe
        }
        if (dto.getDataHora().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("A data e hora não pode estar no futuro.");
        }
        if (dto.getLaminaCm() < 0 || dto.getLaminaCm() > 300) {
            throw new IllegalArgumentException("A lâmina deve estar entre 0 e 300 cm.");
        }
        Trecho trecho = trechoService.buscarEntidade(dto.getTrechoId());
        String status = calcularStatus(dto.getLaminaCm());
        Leitura salva = leituraRepository.save(leituraMapper.toEntity(dto, trecho, status));
        return leituraMapper.toDTO(salva);
    }

    @Transactional
    public void excluir(Long id) {
        Leitura leitura = buscarEntidade(id);
        leituraRepository.delete(leitura);
    }

    public String calcularStatus(int laminaCm) {
        if (laminaCm >= LIMIAR_ALERTA) {
            return "ALERTA";
        }
        if (2 * laminaCm >= LIMIAR_ALERTA) {
            return "ATENCAO";
        }
        return "NORMAL";
    }
}
