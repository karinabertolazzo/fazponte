
package br.com.fazponte.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.fazponte.entity.AtividadeVoluntaria;
import br.com.fazponte.entity.InscricaoVoluntaria;
import br.com.fazponte.entity.TipoUsuario;
import br.com.fazponte.entity.Usuario;
import br.com.fazponte.repository.AtividadeVoluntariaRepository;
import br.com.fazponte.repository.InscricaoVoluntariaRepository;
import br.com.fazponte.repository.UsuarioRepository;

@Service
public class InscricaoVoluntariaService {

    private final InscricaoVoluntariaRepository inscricaoRepository;
    private final AtividadeVoluntariaRepository atividadeRepository;
    private final UsuarioRepository usuarioRepository;

    public InscricaoVoluntariaService(
            InscricaoVoluntariaRepository inscricaoRepository,
            AtividadeVoluntariaRepository atividadeRepository,
            UsuarioRepository usuarioRepository) {
        this.inscricaoRepository = inscricaoRepository;
        this.atividadeRepository = atividadeRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<InscricaoVoluntaria> listarTodas() {
        return inscricaoRepository.findAll();
    }

    public List<InscricaoVoluntaria> listarPorUsuario(Long usuarioId) {
        return inscricaoRepository.findByUsuarioId(usuarioId);
    }

    public List<InscricaoVoluntaria> listarPorAtividade(Long atividadeId) {
        return inscricaoRepository.findByAtividadeVoluntariaId(atividadeId);
    }

    public InscricaoVoluntaria buscarPorId(Long id) {
        return inscricaoRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Inscrição não encontrada."));
    }

    @Transactional
    public InscricaoVoluntaria cadastrar(
            Long atividadeId, Long usuarioId) {

        AtividadeVoluntaria atividade = atividadeRepository
                .findById(atividadeId)
                .filter(AtividadeVoluntaria::getAtivo)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Atividade não encontrada ou inativa."));

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .filter(Usuario::getAtivo)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Participante não encontrado ou inativo."));

        if (usuario.getTipoUsuario() != TipoUsuario.PARTICIPANTE) {
            throw new RuntimeException(
                    "Somente participantes podem se inscrever.");
        }

        if (!"ABERTA".equals(atividade.getStatus())) {
            throw new RuntimeException(
                    "Esta atividade não está aberta para inscrições.");
        }

        boolean jaInscrito = inscricaoRepository
                .existsByUsuarioIdAndAtividadeVoluntariaId(
                        usuarioId, atividadeId);

        if (jaInscrito) {
            throw new RuntimeException(
                    "Você já está inscrito nesta atividade.");
        }

        InscricaoVoluntaria inscricao = new InscricaoVoluntaria();
        inscricao.setAtividadeVoluntaria(atividade);
        inscricao.setUsuario(usuario);
        inscricao.setStatus("PENDENTE");

        return inscricaoRepository.save(inscricao);
    }

    @Transactional
    public InscricaoVoluntaria responderInscricao(
            Long id, Long ongId, String novoStatus) {

        InscricaoVoluntaria inscricao = buscarPorId(id);

        Long ongDaAtividade = inscricao.getAtividadeVoluntaria()
                .getCampanha()
                .getOng()
                .getId();

        if (!ongDaAtividade.equals(ongId)) {
            throw new RuntimeException(
                    "Esta inscrição não pertence à sua ONG.");
        }

        if (!"PENDENTE".equals(inscricao.getStatus())) {
            throw new RuntimeException(
                    "Somente inscrições pendentes podem receber resposta.");
        }

        if (!"APROVADA".equals(novoStatus)
                && !"REJEITADA".equals(novoStatus)) {
            throw new RuntimeException(
                    "A resposta deve ser APROVADA ou REJEITADA.");
        }

        if ("APROVADA".equals(novoStatus)) {

            Long atividadeId = inscricao.getAtividadeVoluntaria().getId();

            long aprovadas = inscricaoRepository
                    .findByAtividadeVoluntariaId(atividadeId)
                    .stream()
                    .filter(i -> "APROVADA".equals(i.getStatus()))
                    .count();

            if (aprovadas >= inscricao.getAtividadeVoluntaria()
                    .getQuantidadeVagas()) {
                throw new RuntimeException(
                        "Não há mais vagas disponíveis nesta atividade.");
            }
        }

        inscricao.setStatus(novoStatus);
        inscricao.setDataResposta(LocalDateTime.now());

        return inscricaoRepository.save(inscricao);
    }
}
