
package br.com.fazponte.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.fazponte.entity.Apadrinhamento;
import br.com.fazponte.entity.Cartinha;
import br.com.fazponte.entity.TipoUsuario;
import br.com.fazponte.entity.Usuario;
import br.com.fazponte.repository.ApadrinhamentoRepository;
import br.com.fazponte.repository.CartinhaRepository;
import br.com.fazponte.repository.UsuarioRepository;

@Service
public class ApadrinhamentoService {

    private static final List<String> STATUS_ATIVOS =
            List.of("APADRINHADA");

    private final ApadrinhamentoRepository apadrinhamentoRepository;
    private final CartinhaRepository cartinhaRepository;
    private final UsuarioRepository usuarioRepository;

    public ApadrinhamentoService(
            ApadrinhamentoRepository apadrinhamentoRepository,
            CartinhaRepository cartinhaRepository,
            UsuarioRepository usuarioRepository) {

        this.apadrinhamentoRepository = apadrinhamentoRepository;
        this.cartinhaRepository = cartinhaRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public List<Apadrinhamento> listarTodos() {
        return apadrinhamentoRepository.findAll();
    }

    public List<Apadrinhamento> listarPorUsuario(Long usuarioId) {
        return apadrinhamentoRepository.findByUsuarioId(usuarioId);
    }

    public List<Apadrinhamento> listarPorCartinha(Long cartinhaId) {
        return apadrinhamentoRepository.findByCartinhaId(cartinhaId);
    }

    public Apadrinhamento buscarPorId(Long id) {
        return apadrinhamentoRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Apadrinhamento não encontrado."));
    }

    @Transactional
    public Apadrinhamento cadastrar(Long cartinhaId, Long usuarioId) {

        Cartinha cartinha = cartinhaRepository
                .buscarPorIdComBloqueio(cartinhaId)
                .filter(Cartinha::getAtivo)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Cartinha não encontrada ou inativa."));

        if (!Boolean.TRUE.equals(cartinha.getCampanha().getAtivo())) {
            throw new RuntimeException(
                    "A campanha desta cartinha está inativa.");
        }

        Usuario usuario = usuarioRepository.findById(usuarioId)
                .filter(Usuario::getAtivo)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Participante não encontrado ou inativo."));

        if (usuario.getTipoUsuario() != TipoUsuario.PARTICIPANTE) {
            throw new RuntimeException(
                    "Somente participantes podem apadrinhar cartinhas.");
        }

        if (!"DISPONIVEL".equals(cartinha.getStatus())) {
            throw new RuntimeException(
                    "Esta cartinha não está disponível.");
        }

        boolean jaApadrinhada = apadrinhamentoRepository
                .existsByCartinhaIdAndStatusIn(
                        cartinhaId, STATUS_ATIVOS);

        if (jaApadrinhada) {
            throw new RuntimeException(
                    "Esta cartinha já possui um padrinho.");
        }

        Apadrinhamento apadrinhamento = new Apadrinhamento();

        apadrinhamento.setCartinha(cartinha);
        apadrinhamento.setUsuario(usuario);
        apadrinhamento.setStatus("APADRINHADA");

        cartinha.setStatus("APADRINHADA");

        cartinhaRepository.save(cartinha);

        return apadrinhamentoRepository.save(apadrinhamento);
    }

    @Transactional
    public Apadrinhamento cancelar(Long id, Long usuarioId) {

        Apadrinhamento registro = buscarPorId(id);

        Long cartinhaId = registro.getCartinha().getId();

        Cartinha cartinha = cartinhaRepository
                .buscarPorIdComBloqueio(cartinhaId)
                .orElseThrow(() ->
                        new RuntimeException("Cartinha não encontrada."));

        Apadrinhamento apadrinhamento = apadrinhamentoRepository
                .buscarPorIdComBloqueio(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Apadrinhamento não encontrado."));

        if (!apadrinhamento.getUsuario().getId().equals(usuarioId)) {
            throw new RuntimeException(
                    "Somente o padrinho pode cancelar este apadrinhamento.");
        }

        if (!"APADRINHADA".equals(apadrinhamento.getStatus())) {
            throw new RuntimeException(
                    "Este apadrinhamento não pode ser cancelado.");
        }

        apadrinhamento.setStatus("CANCELADA");
        cartinha.setStatus("DISPONIVEL");

        cartinhaRepository.save(cartinha);

        return apadrinhamentoRepository.save(apadrinhamento);
    }

    @Transactional
    public Apadrinhamento confirmarEntrega(Long id, Long ongId) {

        Apadrinhamento registro = buscarPorId(id);

        Long cartinhaId = registro.getCartinha().getId();

        Cartinha cartinha = cartinhaRepository
                .buscarPorIdComBloqueio(cartinhaId)
                .orElseThrow(() ->
                        new RuntimeException("Cartinha não encontrada."));

        Apadrinhamento apadrinhamento = apadrinhamentoRepository
                .buscarPorIdComBloqueio(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Apadrinhamento não encontrado."));

        Long ongDaCartinha = cartinha.getCampanha()
                .getOng()
                .getId();

        if (!ongDaCartinha.equals(ongId)) {
            throw new RuntimeException(
                    "Esta cartinha não pertence à sua ONG.");
        }

        if (!"APADRINHADA".equals(apadrinhamento.getStatus())) {
            throw new RuntimeException(
                    "Somente apadrinhamentos ativos podem ser entregues.");
        }

        apadrinhamento.setStatus("ENTREGUE");
        apadrinhamento.setDataEntrega(LocalDateTime.now());

        cartinha.setStatus("ENTREGUE");

        cartinhaRepository.save(cartinha);

        return apadrinhamentoRepository.save(apadrinhamento);
    }
}
