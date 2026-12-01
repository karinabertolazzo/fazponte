
package br.com.fazponte.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.fazponte.entity.Campanha;
import br.com.fazponte.entity.Necessidade;
import br.com.fazponte.repository.CampanhaRepository;
import br.com.fazponte.repository.NecessidadeRepository;

@Service
public class NecessidadeService {

    private final NecessidadeRepository necessidadeRepository;
    private final CampanhaRepository campanhaRepository;

    public NecessidadeService(
            NecessidadeRepository necessidadeRepository,
            CampanhaRepository campanhaRepository) {

        this.necessidadeRepository = necessidadeRepository;
        this.campanhaRepository = campanhaRepository;
    }

    public List<Necessidade> listarTodas() {
        return necessidadeRepository.findByAtivoTrue();
    }

    public List<Necessidade> listarPorCampanha(Long campanhaId) {

        return necessidadeRepository.findByCampanhaIdAndAtivoTrue(campanhaId);
    }

    public Necessidade buscarPorId(Long id) {

        return necessidadeRepository.findById(id)
                .filter(Necessidade::getAtivo)
                .orElseThrow(() ->
                    new RuntimeException("Necessidade não encontrada."));
    }

    @Transactional
    public Necessidade cadastrar(Necessidade necessidade, Long campanhaId) {

        Campanha campanha = campanhaRepository.findById(campanhaId)
                .filter(Campanha::getAtivo)
                .orElseThrow(() ->
                    new RuntimeException("Campanha não encontrada ou inativa."));

        validarNecessidade(necessidade);

        necessidade.setId(null);
        necessidade.setCampanha(campanha);
        necessidade.setAtivo(true);

        return necessidadeRepository.save(necessidade);
    }

    @Transactional
    public Necessidade atualizar(Long id, Necessidade dados) {

        Necessidade necessidade = buscarPorId(id);

        validarNecessidade(dados);

        necessidade.setNome(dados.getNome());
        necessidade.setDescricao(dados.getDescricao());
        necessidade.setQuantidadeNecessaria(dados.getQuantidadeNecessaria());
        necessidade.setUnidadeMedida(dados.getUnidadeMedida());

        return necessidadeRepository.save(necessidade);
    }

    @Transactional
    public void excluir(Long id) {

        Necessidade necessidade = buscarPorId(id);

        necessidade.setAtivo(false);

        necessidadeRepository.save(necessidade);
    }

    private void validarNecessidade(Necessidade necessidade) {

        if (necessidade.getNome() == null ||
                necessidade.getNome().isBlank()) {
            throw new RuntimeException("O nome da necessidade é obrigatório.");
        }

        if (necessidade.getQuantidadeNecessaria() == null ||
                necessidade.getQuantidadeNecessaria().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("A quantidade deve ser maior que zero.");
        }

        if (necessidade.getUnidadeMedida() == null ||
                necessidade.getUnidadeMedida().isBlank()) {
            throw new RuntimeException("A unidade de medida é obrigatória.");
        }
    }
}
