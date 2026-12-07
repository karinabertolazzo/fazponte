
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
        return atividadeRepository.findByCampanhaIdAndAtivoTrue(campanhaId);
    }

    public AtividadeVoluntaria buscarPorId(Long id) {
        return atividadeRepository.findById(id)
                .filter(AtividadeVoluntaria::getAtivo)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Atividade voluntária não encontrada."
                        ));
    }

    @Transactional
    public AtividadeVoluntaria cadastrar(
            AtividadeVoluntaria atividade, Long campanhaId) {

        Campanha campanha = campanhaRepository.findById(campanhaId)
                .filter(Campanha::getAtivo)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Campanha não encontrada ou inativa."
                        ));

        validarPermissao(campanha);
        validarAtividade(atividade);
        validarDuplicidade(atividade, campanhaId, null);

        atividade.setId(null);
        atividade.setCampanha(campanha);
        atividade.setStatus("ABERTA");
        atividade.setAtivo(true);

        // Os campos antigos de data, horário e vagas
        // não são mais utilizados nesta modalidade.

        atividade.setDataAtividade(null);
        atividade.setHorarioInicio(null);
        atividade.setHorarioFim(null);
        atividade.setQuantidadeVagas(null);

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

        // Mantém os campos antigos vazios.
        atividade.setDataAtividade(null);
        atividade.setHorarioInicio(null);
        atividade.setHorarioFim(null);
        atividade.setQuantidadeVagas(null);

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

        boolean duplicada = atividadeRepository
                .findByCampanhaIdAndAtivoTrue(campanhaId)
                .stream()
                .anyMatch(existente ->
                        existente.getTitulo().equalsIgnoreCase(atividade.getTitulo())
                                && (idIgnorado == null
                                || !existente.getId().equals(idIgnorado))
                );

        if (duplicada) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Já existe uma atividade com esse título nesta campanha."
            );
        }
    }

    private void validarAtividade(AtividadeVoluntaria atividade) {

        if (atividade.getTitulo() == null
                || atividade.getTitulo().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O título é obrigatório."
            );
        }

        if (atividade.getTitulo().length() > 150) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "O título deve ter no máximo 150 caracteres."
            );
        }

        if (atividade.getDescricao() == null
                || atividade.getDescricao().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A descrição é obrigatória."
            );
        }
    }
}
