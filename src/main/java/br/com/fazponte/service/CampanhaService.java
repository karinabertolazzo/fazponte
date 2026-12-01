
package br.com.fazponte.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import br.com.fazponte.entity.Campanha;
import br.com.fazponte.entity.Ong;
import br.com.fazponte.entity.Usuario;
import br.com.fazponte.enums.StatusCampanha;
import br.com.fazponte.enums.TipoUsuario;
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

    // CONSULTAS PUBLICAS

    public List<Campanha> listarTodas() {
        return campanhaRepository.findByAtivoTrueAndStatus(
                StatusCampanha.ATIVA
        );
    }

    public List<Campanha> listarPorOng(Long ongId) {
        return campanhaRepository.findByOngIdAndAtivoTrueAndStatus(
                ongId,
                StatusCampanha.ATIVA
        );
    }

    public Campanha buscarPorId(Long id) {
        return campanhaRepository.findById(id)
                .filter(Campanha::getAtivo)
                .filter(campanha ->
                        campanha.getStatus() == StatusCampanha.ATIVA)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Campanha não encontrada."
                    )
                );
    }

    // CONSULTA INTERNA PARA GERENCIAMENTO

    private Campanha buscarCampanhaAtiva(Long id) {
        return campanhaRepository.findById(id)
                .filter(Campanha::getAtivo)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Campanha não encontrada."
                    )
                );
    }

    // VALIDAÇÕES DE AUTENTICAÇÃO E PROPRIEDADE

    private Usuario obterResponsavelAutenticado() {

        Object principal = SecurityContextHolder
                .getContext()
                .getAuthentication()
                .getPrincipal();

        if (!(principal instanceof Usuario usuario)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Usuário não autenticado."
            );
        }

        if (usuario.getTipoUsuario() != TipoUsuario.RESPONSAVEL_ONG) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Apenas responsáveis de ONG podem gerenciar campanhas."
            );
        }

        if (usuario.getOng() == null || !usuario.getOng().getAtivo()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Usuário não possui uma ONG ativa vinculada."
            );
        }

        return usuario;
    }

    private void validarPropriedadeDaCampanha(
            Campanha campanha,
            Usuario usuario) {

        if (!campanha.getOng().getId().equals(usuario.getOng().getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Você não tem permissão para gerenciar esta campanha."
            );
        }
    }

    // CADASTRO

    @Transactional
    public Campanha cadastrar(Campanha campanha, Long ongId) {

        Usuario usuario = obterResponsavelAutenticado();

        if (!usuario.getOng().getId().equals(ongId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Você só pode cadastrar campanhas para sua própria ONG."
            );
        }

        Ong ong = ongRepository.findByIdAndAtivoTrue(ongId)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "ONG não encontrada."
                    )
                );

        if (campanha.getDataInicio() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A data inicial é obrigatória."
            );
        }

        if (campanha.getDataFim() != null &&
                campanha.getDataFim().isBefore(campanha.getDataInicio())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A data final não pode ser anterior à data inicial."
            );
        }

        campanha.setId(null);
        campanha.setOng(ong);
        campanha.setAtivo(true);
        campanha.setStatus(StatusCampanha.RASCUNHO);

        return campanhaRepository.save(campanha);
    }

    // PUBLICAÇÃO

    @Transactional
    public Campanha publicar(Long id) {

        Usuario usuario = obterResponsavelAutenticado();

        Campanha campanha = buscarCampanhaAtiva(id);

        validarPropriedadeDaCampanha(campanha, usuario);

        if (campanha.getStatus() != StatusCampanha.RASCUNHO) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Somente campanhas em rascunho podem ser publicadas."
            );
        }

        campanha.setStatus(StatusCampanha.ATIVA);

        return campanhaRepository.save(campanha);
    }

    // ATUALIZAÇÃO

    @Transactional
    public Campanha atualizar(Long id, Campanha dados) {

        Usuario usuario = obterResponsavelAutenticado();

        Campanha campanha = buscarCampanhaAtiva(id);

        validarPropriedadeDaCampanha(campanha, usuario);

        if (dados.getDataInicio() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A data inicial é obrigatória."
            );
        }

        if (dados.getDataFim() != null &&
                dados.getDataFim().isBefore(dados.getDataInicio())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A data final não pode ser anterior à data inicial."
            );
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

    // EXCLUSÃO

    @Transactional
    public void excluir(Long id) {

        Usuario usuario = obterResponsavelAutenticado();

        Campanha campanha = buscarCampanhaAtiva(id);

        validarPropriedadeDaCampanha(campanha, usuario);

        campanha.setAtivo(false);

        campanhaRepository.save(campanha);
    }

    // CONSULTA AUTENTICADA DAS CAMPANHAS DA PRÓPRIA ONG

    public List<Campanha> listarMinhasCampanhas() {

        Usuario usuario = obterResponsavelAutenticado();

        return campanhaRepository.findByOngIdAndAtivoTrue(
                usuario.getOng().getId()
        );
    }
}
