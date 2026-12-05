
package br.com.fazponte.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import br.com.fazponte.entity.AtividadeVoluntaria;
import br.com.fazponte.entity.Campanha;
import br.com.fazponte.entity.Usuario;
import br.com.fazponte.enums.TipoUsuario;
import br.com.fazponte.repository.AtividadeVoluntariaRepository;
import br.com.fazponte.repository.CampanhaRepository;

@Service
public class AtividadeVoluntariaService {

    private final AtividadeVoluntariaRepository atividadeRepository;
    private final CampanhaRepository campanhaRepository;

    public AtividadeVoluntariaService(
            AtividadeVoluntariaRepository atividadeRepository,
            CampanhaRepository campanhaRepository) {

        this.atividadeRepository = atividadeRepository;
        this.campanhaRepository = campanhaRepository;
    }

    public List<AtividadeVoluntaria> listarTodas() {
        return atividadeRepository.findByAtivoTrue();
    }

    public List<AtividadeVoluntaria> listarPorCampanha(Long campanhaId) {
        return atividadeRepository
                .findByCampanhaIdAndAtivoTrue(campanhaId);
    }

    public AtividadeVoluntaria buscarPorId(Long id) {
        return atividadeRepository.findById(id)
                .filter(AtividadeVoluntaria::getAtivo)
                .orElseThrow(() ->
                    new RuntimeException("Atividade voluntária não encontrada."));
    }

    @Transactional
    public AtividadeVoluntaria cadastrar(
            AtividadeVoluntaria atividade, Long campanhaId) {

        Campanha campanha = campanhaRepository.findById(campanhaId)
                .filter(Campanha::getAtivo)
                .orElseThrow(() ->
                    new RuntimeException("Campanha não encontrada ou inativa."));

        validarPermissao(campanha);
        validarAtividade(atividade);
        validarDuplicidade(atividade, campanhaId, null);

        atividade.setId(null);
        atividade.setCampanha(campanha);
        atividade.setStatus("ABERTA");
        atividade.setAtivo(true);

        return atividadeRepository.save(atividade);
    }

    @Transactional
    public AtividadeVoluntaria atualizar(
            Long id, AtividadeVoluntaria dados) {

        AtividadeVoluntaria atividade = buscarPorId(id);

        validarPermissao(atividade.getCampanha());
        validarAtividade(dados);

        validarDuplicidade(
                dados,
                atividade.getCampanha().getId(),
                id
        );

        atividade.setTitulo(dados.getTitulo());
        atividade.setDescricao(dados.getDescricao());
        atividade.setDataAtividade(dados.getDataAtividade());
        atividade.setHorarioInicio(dados.getHorarioInicio());
        atividade.setHorarioFim(dados.getHorarioFim());
        atividade.setQuantidadeVagas(dados.getQuantidadeVagas());

        return atividadeRepository.save(atividade);
    }

    @Transactional
    public void excluir(Long id) {

        AtividadeVoluntaria atividade = buscarPorId(id);

        validarPermissao(atividade.getCampanha());

        atividade.setAtivo(false);
        atividadeRepository.save(atividade);
    }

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
                    "Você não tem permissão para gerenciar atividades desta campanha."
            );
        }
    }

    private void validarDuplicidade(
            AtividadeVoluntaria atividade,
            Long campanhaId,
            Long idIgnorado) {

        boolean duplicada;

        if (idIgnorado == null) {

            duplicada = atividadeRepository
                    .existsByCampanhaIdAndTituloIgnoreCaseAndDataAtividadeAndHorarioInicioAndHorarioFimAndAtivoTrue(
                            campanhaId,
                            atividade.getTitulo(),
                            atividade.getDataAtividade(),
                            atividade.getHorarioInicio(),
                            atividade.getHorarioFim()
                    );

        } else {

            duplicada = atividadeRepository
                    .existsByCampanhaIdAndTituloIgnoreCaseAndDataAtividadeAndHorarioInicioAndHorarioFimAndAtivoTrueAndIdNot(
                            campanhaId,
                            atividade.getTitulo(),
                            atividade.getDataAtividade(),
                            atividade.getHorarioInicio(),
                            atividade.getHorarioFim(),
                            idIgnorado
                    );
        }

        if (duplicada) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Já existe uma atividade com essas informações nesta campanha."
            );
        }
    }

    private void validarAtividade(AtividadeVoluntaria atividade) {

        if (atividade.getTitulo() == null
                || atividade.getTitulo().isBlank()) {
            throw new RuntimeException("O título é obrigatório.");
        }

        if (atividade.getDescricao() == null
                || atividade.getDescricao().isBlank()) {
            throw new RuntimeException("A descrição é obrigatória.");
        }

        if (atividade.getDataAtividade() == null) {
            throw new RuntimeException("A data da atividade é obrigatória.");
        }

        if (atividade.getHorarioInicio() == null
                || atividade.getHorarioFim() == null) {
            throw new RuntimeException("Os horários são obrigatórios.");
        }

        if (!atividade.getHorarioFim().isAfter(atividade.getHorarioInicio())) {
            throw new RuntimeException(
                    "O horário final deve ser posterior ao inicial.");
        }

        if (atividade.getQuantidadeVagas() == null
                || atividade.getQuantidadeVagas() <= 0) {
            throw new RuntimeException(
                    "A quantidade de vagas deve ser maior que zero.");
        }
    }
}
