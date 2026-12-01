
package br.com.fazponte.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.fazponte.entity.Campanha;
import br.com.fazponte.entity.Ong;
import br.com.fazponte.enums.StatusCampanha;
import br.com.fazponte.repository.CampanhaRepository;
import br.com.fazponte.repository.OngRepository;

@Service
public class CampanhaService {

    private final CampanhaRepository campanhaRepository;
    private final OngRepository ongRepository;

    public CampanhaService(
            CampanhaRepository campanhaRepository,
            OngRepository ongRepository) {

        this.campanhaRepository = campanhaRepository;
        this.ongRepository = ongRepository;
    }

    public List<Campanha> listarTodas() {
        return campanhaRepository.findByAtivoTrue();
    }

    public List<Campanha> listarPorOng(Long ongId) {
        return campanhaRepository.findByOngIdAndAtivoTrue(ongId);
    }

    public Campanha buscarPorId(Long id) {
        return campanhaRepository.findById(id)
                .filter(Campanha::getAtivo)
                .orElseThrow(() ->
                    new RuntimeException("Campanha não encontrada."));
    }

    @Transactional
    public Campanha cadastrar(Campanha campanha, Long ongId) {

        Ong ong = ongRepository.findById(ongId)
                .orElseThrow(() ->
                    new RuntimeException("ONG não encontrada."));

        if (campanha.getDataFim() != null &&
                campanha.getDataFim().isBefore(campanha.getDataInicio())) {
            throw new RuntimeException(
                    "A data final não pode ser anterior à data inicial.");
        }

        campanha.setId(null);
        campanha.setOng(ong);
        campanha.setAtivo(true);
        campanha.setStatus(StatusCampanha.RASCUNHO);

        return campanhaRepository.save(campanha);
    }

    @Transactional
    public Campanha atualizar(Long id, Campanha dados) {

        Campanha campanha = buscarPorId(id);

        if (dados.getDataFim() != null &&
                dados.getDataFim().isBefore(dados.getDataInicio())) {
            throw new RuntimeException(
                    "A data final não pode ser anterior à data inicial.");
        }

        campanha.setTitulo(dados.getTitulo());
        campanha.setDescricao(dados.getDescricao());
        campanha.setTipoCampanha(dados.getTipoCampanha());
        campanha.setTipoParticipacao(dados.getTipoParticipacao());
        campanha.setDataInicio(dados.getDataInicio());
        campanha.setDataFim(dados.getDataFim());
        campanha.setImagemUrl(dados.getImagemUrl());

        return campanhaRepository.save(campanha);
    }

    @Transactional
    public void excluir(Long id) {

        Campanha campanha = buscarPorId(id);
        campanha.setAtivo(false);

        campanhaRepository.save(campanha);
    }
}
