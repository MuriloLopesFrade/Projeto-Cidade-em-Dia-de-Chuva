package br.com.fiap.murilo561545.service;

import br.com.fiap.murilo561545.domain.Bairro;
import br.com.fiap.murilo561545.dto.BairroDTO;
import br.com.fiap.murilo561545.mapper.BairroMapper;
import br.com.fiap.murilo561545.repository.BairroRepository;
import br.com.fiap.murilo561545.repository.TrechoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class BairroService {

    public static final List<String> ZONAS = List.of("Centro", "Norte", "Sul", "Leste", "Oeste");

    private final BairroRepository bairroRepository;
    private final TrechoRepository trechoRepository;
    private final BairroMapper bairroMapper;

    public BairroService(BairroRepository bairroRepository,
                         TrechoRepository trechoRepository,
                         BairroMapper bairroMapper) {
        this.bairroRepository = bairroRepository;
        this.trechoRepository = trechoRepository;
        this.bairroMapper = bairroMapper;
    }

    public List<BairroDTO> listar() {
        return bairroRepository.findAllByOrderByNomeAsc()
                .stream()
                .map(bairroMapper::toDTO)
                .toList();
    }

    public BairroDTO buscarPorId(Long id) {
        return bairroMapper.toDTO(buscarEntidade(id));
    }

    public Bairro buscarEntidade(Long id) {
        return bairroRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Bairro não encontrado (id " + id + ")."));
    }

    @Transactional
    public BairroDTO salvar(BairroDTO dto) {
        if (dto.getId() != null) {
            buscarEntidade(dto.getId()); // alteração: garante que o bairro existe
        }
        if (!ZONAS.contains(dto.getZona())) {
            throw new IllegalArgumentException("Zona inválida. Escolha uma destas: " + String.join(", ", ZONAS) + ".");
        }
        Bairro salvo = bairroRepository.save(bairroMapper.toEntity(dto));
        return bairroMapper.toDTO(salvo);
    }

    // Regra R2: um bairro que tem trechos não pode ser excluído
    @Transactional
    public void excluir(Long id) {
        Bairro bairro = buscarEntidade(id);
        if (trechoRepository.existsByBairroId(id)) {
            throw new IllegalArgumentException("O bairro \"" + bairro.getNome()
                    + "\" não pode ser excluído porque possui trechos cadastrados.");
        }
        bairroRepository.delete(bairro);
    }
}
