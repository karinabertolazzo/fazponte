
package br.com.fazponte.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import br.com.fazponte.entity.Campanha;
import br.com.fazponte.entity.ProgramacaoCampanha;
import br.com.fazponte.entity.Usuario;
import br.com.fazponte.enums.TipoUsuario;
import br.com.fazponte.repository.CampanhaRepository;
import br.com.fazponte.repository.ProgramacaoCampanhaRepository;

@Service
public class ProgramacaoCampanhaService {

    private final ProgramacaoCampanhaRepository programacaoRepository;
    private final CampanhaRepository campanhaRepository;

    public ProgramacaoCampanhaService(
            ProgramacaoCampanhaRepository programacaoRepository,
            CampanhaRepository campanhaRepository) {

        this.programacaoRepository = programacaoRepository;
        this.campanhaRepository = campanhaRepository;
    }

    // LISTAGEM PÚBLICA DAS PROGRAMAÇÕES DE UMA CAMPANHA
    public List<ProgramacaoCampanha> listarPorCampanha(Long campanhaId) {

        buscarCampanha(campanhaId);

        return programacaoRepository
                .findByCampanhaIdAndAtivoTrueOrderByDataEventoAsc(campanhaId);
    }

    // BUSCA POR ID: EXIGE PERMISSÃO DA ONG
    public ProgramacaoCampanha buscarPorId(Long id) {

        ProgramacaoCampanha programacao = programacaoRepository.findById(id)
                .filter(ProgramacaoCampanha::getAtivo)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Programação não encontrada."
                        ));

        validarPermissao(programacao.getCampanha());

        return programacao;
    }

    // CADASTRO DE PROGRAMAÇÃO
    @Transactional
    public ProgramacaoCampanha cadastrar(
            ProgramacaoCampanha dados,
            Long campanhaId) {

        Campanha campanha = buscarCampanha(campanhaId);

        validarPermissao(campanha);
        validarProgramacao(dados);

        boolean duplicada = programacaoRepository
                .existsByCampanhaIdAndDataEventoAndAtivoTrue(
                        campanhaId,
                        dados.getDataEvento()
                );

        if (duplicada) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Já existe uma programação ativa para essa data nesta campanha."
            );
        }

        ProgramacaoCampanha programacao = new ProgramacaoCampanha();

        programacao.setCampanha(campanha);
        programacao.setDataEvento(dados.getDataEvento());
        programacao.setHorarioInicio(dados.getHorarioInicio());
        programacao.setHorarioFim(dados.getHorarioFim());
        programacao.setAtivo(true);

        return programacaoRepository.save(programacao);
    }

    // ATUALIZAÇÃO DE PROGRAMAÇÃO
    @Transactional
    public ProgramacaoCampanha atualizar(
            Long id,
            ProgramacaoCampanha dados) {

        ProgramacaoCampanha programacao = buscarPorId(id);

        validarProgramacao(dados);

        boolean duplicada = programacaoRepository
                .findByCampanhaIdAndAtivoTrueOrderByDataEventoAsc(
                        programacao.getCampanha().getId()
                )
                .stream()
                .anyMatch(existente ->
                        existente.getDataEvento().equals(dados.getDataEvento())
                                && !existente.getId().equals(id)
                );

        if (duplicada) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Já existe uma programação ativa para essa data nesta campanha."
            );
        }

        programacao.setDataEvento(dados.getDataEvento());
        programacao.setHorarioInicio(dados.getHorarioInicio());
        programacao.setHorarioFim(dados.getHorarioFim());

        return programacaoRepository.save(programacao);
    }

    // EXCLUSÃO LÓGICA DE PROGRAMAÇÃO
    @Transactional
    public void excluir(Long id) {

        ProgramacaoCampanha programacao = buscarPorId(id);

        programacao.setAtivo(false);

        programacaoRepository.save(programacao);
    }

    // LOCALIZA CAMPANHA ATIVA
    private Campanha buscarCampanha(Long campanhaId) {

        return campanhaRepository.findById(campanhaId)
                .filter(Campanha::getAtivo)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Campanha não encontrada ou inativa."
                        ));
    }

    // VALIDA SE O RESPONSÁVEL PODE GERENCIAR A CAMPANHA
    private void validarPermissao(Campanha campanha) {

        Authentication autenticacao =
                SecurityContextHolder.getContext().getAuthentication();

        if (autenticacao == null
                || !autenticacao.isAuthenticated()
                || !(autenticacao.getPrincipal() instanceof Usuario usuario)) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "É necessário estar autenticado."
            );
        }

        if (usuario.getTipoUsuario() != TipoUsuario.RESPONSAVEL_ONG
                || usuario.getOng() == null
                || campanha.getOng() == null
                || !usuario.getOng().getId().equals(campanha.getOng().getId())) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Você não tem permissão para gerenciar a programação desta campanha."
            );
        }
    }

    // VALIDA DATA E HORÁRIOS
    private void validarProgramacao(ProgramacaoCampanha dados) {

        if (dados.getDataEvento() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A data do evento é obrigatória."
            );
        }

        if (dados.getHorarioInicio() == null
                || dados.getHorarioFim() == null) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Os horários de início e término são obrigatórios."
            );
        }

        if (!dados.getHorarioFim().isAfter(dados.getHorarioInicio())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O horário final deve ser posterior ao horário inicial."
            );
        }
    }
}
