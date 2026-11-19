package br.com.fiap.murilo561545.service;

import br.com.fiap.murilo561545.domain.Bairro;
import br.com.fiap.murilo561545.domain.Trecho;
import br.com.fiap.murilo561545.dto.TrechoDTO;
import br.com.fiap.murilo561545.mapper.TrechoMapper;
import br.com.fiap.murilo561545.repository.LeituraRepository;
import br.com.fiap.murilo561545.repository.TrechoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class TrechoService {

    public static final List<String> TIPOS_CALCADA = List.of("Regular", "Irregular", "Escadaria", "Sem iluminação");

    private final TrechoRepository trechoRepository;
    private final LeituraRepository leituraRepository;
    private final TrechoMapper trechoMapper;
    private final BairroService bairroService;

    public TrechoService(TrechoRepository trechoRepository,
                         LeituraRepository leituraRepository,
                         TrechoMapper trechoMapper,
                         BairroService bairroService) {
        this.trechoRepository = trechoRepository;
        this.leituraRepository = leituraRepository;
        this.trechoMapper = trechoMapper;
        this.bairroService = bairroService;
    }

    public List<TrechoDTO> listar() {
        return trechoRepository.findAllByOrderByBairroNomeAscLogradouroAsc()
                .stream()
                .map(trechoMapper::toDTO)
                .toList();
    }

    public TrechoDTO buscarPorId(Long id) {
        return trechoMapper.toDTO(buscarEntidade(id));
    }

    public Trecho buscarEntidade(Long id) {
        return trechoRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Trecho não encontrado (id " + id + ")."));
    }

    @Transactional
    public TrechoDTO salvar(TrechoDTO dto) {
        if (dto.getId() != null) {
            buscarEntidade(dto.getId());
        }
        if (!TIPOS_CALCADA.contains(dto.getTipoCalcada())) {
            throw new IllegalArgumentException("Tipo de calçada inválido. Escolha um destes: "
                    + String.join(", ", TIPOS_CALCADA) + ".");
        }
        Bairro bairro = bairroService.buscarEntidade(dto.getBairroId());
        Trecho salvo = trechoRepository.save(trechoMapper.toEntity(dto, bairro));
        return trechoMapper.toDTO(salvo);
    }

    @Transactional
    public void excluir(Long id) {
        Trecho trecho = buscarEntidade(id);
        if (leituraRepository.existsByTrechoId(id)) {
            throw new IllegalArgumentException("O trecho \"" + trecho.getLogradouro()
                    + "\" não pode ser excluído porque possui leituras registradas.");
        }
        trechoRepository.delete(trecho);
    }
}
