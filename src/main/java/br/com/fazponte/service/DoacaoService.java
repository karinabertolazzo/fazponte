
package br.com.fazponte.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.fazponte.entity.Doacao;
import br.com.fazponte.entity.Necessidade;
import br.com.fazponte.entity.Usuario;
import br.com.fazponte.repository.DoacaoRepository;
import br.com.fazponte.repository.NecessidadeRepository;
import br.com.fazponte.repository.UsuarioRepository;

@Service
public class DoacaoService {

    private final DoacaoRepository doacaoRepository;
    private final NecessidadeRepository necessidadeRepository;
    private final UsuarioRepository usuarioRepository;

    public DoacaoService(
            DoacaoRepository doacaoRepository,
            NecessidadeRepository necessidadeRepository,
            UsuarioRepository usuarioRepository) {
        this.doacaoRepository = doacaoRepository;
        this.necessidadeRepository = necessidadeRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<Doacao> listarTodas() {
        return doacaoRepository.findAll();
    }

    public List<Doacao> listarPorUsuario(Long usuarioId) {
        return doacaoRepository.findByUsuarioId(usuarioId);
    }

    public List<Doacao> listarPorNecessidade(Long necessidadeId) {
        return doacaoRepository.findByNecessidadeId(necessidadeId);
    }

    public Doacao buscarPorId(Long id) {
        return doacaoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Doação não encontrada."));
    }

    @Transactional
    public Doacao cadastrar(Doacao doacao, Long necessidadeId, Long usuarioId) {

        Necessidade necessidade = necessidadeRepository.findById(necessidadeId)
                .filter(Necessidade::getAtivo)
                .orElseThrow(() ->
                        new RuntimeException("Necessidade não encontrada ou inativa."));

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .filter(Usuario::getAtivo)
                .orElseThrow(() ->
                        new RuntimeException("Participante não encontrado ou inativo."));

        if (doacao.getQuantidade() == null
                || doacao.getQuantidade().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("A quantidade deve ser maior que zero.");
        }

        doacao.setId(null);
        doacao.setNecessidade(necessidade);
        doacao.setUsuario(usuario);
        doacao.setStatus("PENDENTE");
        doacao.setDataConfirmacao(null);

        return doacaoRepository.save(doacao);
    }

    @Transactional
    public Doacao confirmarRecebimento(Long id, Long ongId) {

        Doacao doacao = buscarPorId(id);

        Long ongResponsavel = doacao.getNecessidade()
                .getCampanha()
                .getOng()
                .getId();

        if (!ongResponsavel.equals(ongId)) {
            throw new RuntimeException(
                    "Esta doação não pertence à ONG responsável.");
        }

        if (!"PENDENTE".equals(doacao.getStatus())) {
            throw new RuntimeException(
                    "Somente doações pendentes podem ser confirmadas.");
        }

        doacao.setStatus("CONFIRMADA");
        doacao.setDataConfirmacao(LocalDateTime.now());

        return doacaoRepository.save(doacao);
    }
}
