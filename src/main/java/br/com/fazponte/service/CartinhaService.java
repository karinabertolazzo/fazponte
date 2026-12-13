package br.com.fazponte.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import br.com.fazponte.dto.CartinhaCadastroDTO;
import br.com.fazponte.entity.Campanha;
import br.com.fazponte.entity.Cartinha;
import br.com.fazponte.entity.Usuario;
import br.com.fazponte.enums.StatusCampanha;
import br.com.fazponte.enums.TipoCampanha;
import br.com.fazponte.enums.TipoUsuario;
import br.com.fazponte.repository.CampanhaRepository;
import br.com.fazponte.repository.CartinhaRepository;

@Service
public class CartinhaService {

    public static final String DISPONIVEL = "DISPONIVEL";
    public static final String APADRINHADA = "APADRINHADA";
    public static final String ENTREGUE = "ENTREGUE";

    // Evita que uma pessoa "reserve" todas as cartinhas.
    private static final int MAX_APADRINHADAS_POR_PESSOA = 5;

    private final CartinhaRepository cartinhaRepository;
    private final CampanhaRepository campanhaRepository;

    public CartinhaService(
            CartinhaRepository cartinhaRepository,
            CampanhaRepository campanhaRepository) {
        this.cartinhaRepository = cartinhaRepository;
        this.campanhaRepository = campanhaRepository;
    }

    // ------------------------------------------------------------------
    // CONSULTAS PÚBLICAS (nenhum dado do padrinho sai daqui)
    // ------------------------------------------------------------------

    public List<Cartinha> listarTodas() {
        return cartinhaRepository.findByAtivoTrue();
    }

    // Só mostra cartinhas de campanhas ativas e publicadas.
    public List<Cartinha> listarPorCampanha(Long campanhaId) {

        boolean campanhaPublica = campanhaRepository.findById(campanhaId)
                .filter(Campanha::getAtivo)
                .filter(c -> c.getStatus() == StatusCampanha.ATIVA)
                .isPresent();

        if (!campanhaPublica) {
            return List.of();
        }

        return cartinhaRepository.findByCampanhaIdAndAtivoTrue(campanhaId);
    }

    public Cartinha buscarPorId(Long id) {
        return cartinhaRepository.findById(id)
                .filter(Cartinha::getAtivo)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Cartinha não encontrada."));
    }

    // ------------------------------------------------------------------
    // CADASTRO (usado também pelo CampanhaService ao criar a campanha)
    // ------------------------------------------------------------------

    @Transactional
    public Cartinha cadastrar(Cartinha cartinha, Long campanhaId) {

        Campanha campanha = campanhaRepository.findById(campanhaId)
                .filter(Campanha::getAtivo)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Campanha não encontrada ou inativa."));

        validarConteudo(
                cartinha.getTitulo(),
                cartinha.getMensagem(),
                cartinha.getImagemUrl());

        cartinha.setId(null);
        cartinha.setCampanha(campanha);
        cartinha.setStatus(DISPONIVEL);
        limparPadrinho(cartinha);
        cartinha.setAtivo(true);

        return cartinhaRepository.save(cartinha);
    }

    // ------------------------------------------------------------------
    // AÇÕES DA ONG (só a ONG dona da campanha)
    // ------------------------------------------------------------------

    @Transactional
    public Cartinha cadastrarComoOng(Long campanhaId, CartinhaCadastroDTO dados) {

        Usuario usuario = obterResponsavelOng();

        Campanha campanha = campanhaRepository.findById(campanhaId)
                .filter(Campanha::getAtivo)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Campanha não encontrada."));

        if (!campanha.getOng().getId().equals(usuario.getOng().getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Esta campanha não pertence à sua ONG.");
        }

        if (campanha.getTipoCampanha() != TipoCampanha.APADRINHAMENTO_NATAL) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cartinhas só podem ser cadastradas em campanhas de apadrinhamento de Natal.");
        }

        Cartinha cartinha = new Cartinha();
        copiarDados(cartinha, dados);

        return cadastrar(cartinha, campanhaId);
    }

    @Transactional
    public Cartinha atualizarComoOng(Long id, CartinhaCadastroDTO dados) {

        Cartinha cartinha = buscarDaMinhaOng(id);

        validarConteudo(dados.getTitulo(), dados.getMensagem(), dados.getImagemUrl());
        copiarDados(cartinha, dados);

        return cartinhaRepository.save(cartinha);
    }

    @Transactional
    public void excluirComoOng(Long id) {

        Cartinha cartinha = buscarDaMinhaOng(id);

        if (APADRINHADA.equals(cartinha.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Esta cartinha está apadrinhada. Cancele o apadrinhamento antes de excluir.");
        }

        cartinha.setAtivo(false);
        cartinhaRepository.save(cartinha);
    }

    @Transactional(readOnly = true)
    public List<Cartinha> listarDaMinhaOng() {
        Usuario usuario = obterResponsavelOng();
        return cartinhaRepository
                .findByCampanhaOngIdAndAtivoTrueOrderByDataCadastroDesc(
                        usuario.getOng().getId());
    }

    // A ONG cancela o apadrinhamento (ex.: o padrinho não entrou em contato).
    // A cartinha volta a ficar disponível para a próxima pessoa.
    @Transactional
    public Cartinha cancelarApadrinhamento(Long id) {

        Usuario usuario = obterResponsavelOng();

        Cartinha cartinha = cartinhaRepository.buscarPorIdComBloqueio(id)
                .filter(Cartinha::getAtivo)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Cartinha não encontrada."));

        exigirDona(cartinha, usuario);

        if (!APADRINHADA.equals(cartinha.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Só é possível cancelar o apadrinhamento de uma cartinha apadrinhada.");
        }

        cartinha.setStatus(DISPONIVEL);
        limparPadrinho(cartinha);

        return cartinhaRepository.save(cartinha);
    }

    @Transactional
    public Cartinha marcarEntregue(Long id) {

        Cartinha cartinha = buscarDaMinhaOng(id);

        if (!APADRINHADA.equals(cartinha.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Só uma cartinha apadrinhada pode ser marcada como entregue.");
        }

        cartinha.setStatus(ENTREGUE);

        return cartinhaRepository.save(cartinha);
    }

    // ------------------------------------------------------------------
    // AÇÕES DO PADRINHO (qualquer usuário logado)
    // ------------------------------------------------------------------

    @Transactional
    public Cartinha apadrinhar(Long id, String telefone) {

        Usuario usuario = obterUsuarioLogado();

        String digitos = telefone == null ? "" : telefone.replaceAll("\\D", "");
        if (digitos.length() < 10 || digitos.length() > 13) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Informe um telefone válido com DDD.");
        }

        // Lock: se duas pessoas clicarem juntas, só a primeira consegue.
        Cartinha cartinha = cartinhaRepository.buscarPorIdComBloqueio(id)
                .filter(Cartinha::getAtivo)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Cartinha não encontrada."));

        Campanha campanha = cartinha.getCampanha();

        if (!Boolean.TRUE.equals(campanha.getAtivo())
                || campanha.getStatus() != StatusCampanha.ATIVA) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Esta campanha não está recebendo apadrinhamentos.");
        }

        if (campanha.getPrazoParticipacao() != null
                && campanha.getPrazoParticipacao().isBefore(LocalDateTime.now())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "O prazo para participar desta campanha já terminou.");
        }

        if (!DISPONIVEL.equals(cartinha.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Esta cartinha já foi apadrinhada por outra pessoa.");
        }

        long ativas = cartinhaRepository.countByPadrinhoIdAndStatusAndAtivoTrue(
                usuario.getId(), APADRINHADA);
        if (ativas >= MAX_APADRINHADAS_POR_PESSOA) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Você já está com " + MAX_APADRINHADAS_POR_PESSOA
                            + " cartinhas em andamento. Conclua uma delas para apadrinhar outra.");
        }

        cartinha.setStatus(APADRINHADA);
        cartinha.setPadrinho(usuario);
        cartinha.setPadrinhoNome(usuario.getNomeCompleto());
        cartinha.setPadrinhoTelefone(digitos);
        cartinha.setDataApadrinhamento(LocalDateTime.now());

        return cartinhaRepository.save(cartinha);
    }

    // O próprio padrinho desiste e a cartinha volta para a fila.
    @Transactional
    public Cartinha desistir(Long id) {

        Usuario usuario = obterUsuarioLogado();

        Cartinha cartinha = cartinhaRepository.buscarPorIdComBloqueio(id)
                .filter(Cartinha::getAtivo)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Cartinha não encontrada."));

        boolean ehMinha = cartinha.getPadrinho() != null
                && cartinha.getPadrinho().getId().equals(usuario.getId());

        if (!ehMinha || !APADRINHADA.equals(cartinha.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Você não pode desistir desta cartinha.");
        }

        cartinha.setStatus(DISPONIVEL);
        limparPadrinho(cartinha);

        return cartinhaRepository.save(cartinha);
    }

    @Transactional(readOnly = true)
    public List<Cartinha> listarMinhas() {
        Usuario usuario = obterUsuarioLogado();
        return cartinhaRepository
                .findByPadrinhoIdAndAtivoTrueOrderByDataApadrinhamentoDesc(usuario.getId());
    }

    // ------------------------------------------------------------------
    // APOIO
    // ------------------------------------------------------------------

    private void validarConteudo(String titulo, String mensagem, String imagemUrl) {

        if (titulo == null || titulo.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "O título da cartinha é obrigatório.");
        }

        if (titulo.trim().length() > 150) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "O título deve ter no máximo 150 caracteres.");
        }

        boolean semMensagem = mensagem == null || mensagem.isBlank();
        boolean semImagem = imagemUrl == null || imagemUrl.isBlank();

        if (semMensagem && semImagem) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Envie a imagem da cartinha (ou escreva a mensagem).");
        }
    }

    private void copiarDados(Cartinha cartinha, CartinhaCadastroDTO dados) {
        cartinha.setTitulo(dados.getTitulo() == null ? null : dados.getTitulo().trim());
        cartinha.setMensagem(vazioParaNulo(dados.getMensagem()));
        cartinha.setSugestaoPresente(vazioParaNulo(dados.getSugestaoPresente()));
        cartinha.setImagemUrl(vazioParaNulo(dados.getImagemUrl()));
    }

    private String vazioParaNulo(String valor) {
        return (valor == null || valor.isBlank()) ? null : valor.trim();
    }

    private void limparPadrinho(Cartinha cartinha) {
        cartinha.setPadrinho(null);
        cartinha.setPadrinhoNome(null);
        cartinha.setPadrinhoTelefone(null);
        cartinha.setDataApadrinhamento(null);
    }

    private Cartinha buscarDaMinhaOng(Long id) {
        Usuario usuario = obterResponsavelOng();
        Cartinha cartinha = buscarPorId(id);
        exigirDona(cartinha, usuario);
        return cartinha;
    }

    private void exigirDona(Cartinha cartinha, Usuario usuario) {
        Long ongDaCartinha = cartinha.getCampanha().getOng().getId();
        if (!ongDaCartinha.equals(usuario.getOng().getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Esta cartinha não pertence à sua ONG.");
        }
    }

    private Usuario obterUsuarioLogado() {

        var autenticacao = SecurityContextHolder.getContext().getAuthentication();

        if (autenticacao == null || !autenticacao.isAuthenticated()
                || !(autenticacao.getPrincipal() instanceof Usuario usuario)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Faça login para continuar.");
        }

        return usuario;
    }

    private Usuario obterResponsavelOng() {

        Usuario usuario = obterUsuarioLogado();

        if (usuario.getTipoUsuario() != TipoUsuario.RESPONSAVEL_ONG) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Apenas responsáveis de ONG podem gerenciar cartinhas.");
        }

        if (usuario.getOng() == null || !usuario.getOng().getAtivo()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Usuário não possui uma ONG ativa vinculada.");
        }

        return usuario;
    }
}