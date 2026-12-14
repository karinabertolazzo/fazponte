package br.com.fazponte.service;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import br.com.fazponte.dto.OngAtualizacaoDTO;
import br.com.fazponte.dto.OngCadastroDTO;
import br.com.fazponte.dto.OngRespostaDTO;
import br.com.fazponte.entity.Ong;
import br.com.fazponte.entity.Usuario;
import br.com.fazponte.enums.TipoUsuario;
import br.com.fazponte.repository.OngRepository;
import br.com.fazponte.repository.UsuarioRepository;

@Service
public class OngService {

    private final OngRepository ongRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final GeocodificacaoService geocodificacaoService;

    public OngService(
            OngRepository ongRepository,
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            GeocodificacaoService geocodificacaoService) {

        this.ongRepository = ongRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.geocodificacaoService = geocodificacaoService;
    }

    // Lista somente ONGs ativas.
    @Transactional(readOnly = true)
    public List<OngRespostaDTO> listarTodas() {

        return ongRepository.findAllByAtivoTrue()
                .stream()
                .map(OngRespostaDTO::new)
                .toList();
    }

    // Busca uma ONG ativa pelo ID.
    @Transactional(readOnly = true)
    public OngRespostaDTO buscarPorId(Long id) {

        Ong ong = ongRepository.findByIdAndAtivoTrue(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "ONG não encontrada."
                ));

        return new OngRespostaDTO(ong);
    }

    // Cadastra a ONG e sua conta de responsável.
    @Transactional
    public OngRespostaDTO cadastrar(OngCadastroDTO dto) {

        String emailInstitucional =
                normalizarEmail(dto.getEmailInstitucional());

        String emailAcesso =
                normalizarEmail(dto.getEmailAcesso());

        String cnpj = normalizarCnpj(dto.getCnpj());

        if (!dto.getSenha().equals(dto.getConfirmarSenha())) {
            throw new RuntimeException("As senhas não conferem.");
        }

        if (ongRepository.existsByEmailInstitucionalIgnoreCase(
                emailInstitucional)) {

            throw new RuntimeException(
                    "Este e-mail institucional já está cadastrado.");
        }

        if (cnpj != null && ongRepository.existsByCnpj(cnpj)) {
            throw new RuntimeException(
                    "Este CNPJ já está cadastrado.");
        }

        if (usuarioRepository.existsByEmailAcesso(emailAcesso)) {
            throw new RuntimeException(
                    "Este e-mail de acesso já está cadastrado.");
        }

        Ong ong = new Ong();

        preencherDadosInstitucionais(ong, dto);

        atualizarCoordenadas(ong);

        ong.setEmailInstitucional(emailInstitucional);
        ong.setCnpj(cnpj);
        ong.setAtivo(true);

        Ong ongSalva = ongRepository.save(ong);

        Usuario responsavel = new Usuario();

        responsavel.setNomeCompleto(
                dto.getNomeResponsavel().trim());

        responsavel.setEmailAcesso(emailAcesso);

        responsavel.setSenhaHash(
                passwordEncoder.encode(dto.getSenha()));

        responsavel.setTipoUsuario(
                TipoUsuario.RESPONSAVEL_ONG);

        responsavel.setOng(ongSalva);
        responsavel.setAtivo(true);

        usuarioRepository.save(responsavel);

        return new OngRespostaDTO(ongSalva);
    }

    // Consulta a ONG vinculada ao responsável autenticado.
    @Transactional(readOnly = true)
    public OngRespostaDTO buscarMinhaOng(Usuario usuarioAutenticado) {

        Ong ong = obterOngDoResponsavel(usuarioAutenticado);

        return new OngRespostaDTO(ong);
    }

    // Atualiza os dados institucionais da própria ONG.
    @Transactional
    public OngRespostaDTO atualizarMinhaOng(
            Usuario usuarioAutenticado,
            OngAtualizacaoDTO dto) {

        Ong ong = obterOngDoResponsavel(usuarioAutenticado);

        String emailInstitucional =
                normalizarEmail(dto.getEmailInstitucional());

        String cnpj = normalizarCnpj(dto.getCnpj());

        if (ongRepository.existsByEmailInstitucionalIgnoreCaseAndIdNot(
                emailInstitucional, ong.getId())) {

            throw new RuntimeException(
                    "Este e-mail institucional já pertence a outra ONG.");
        }

        if (cnpj != null &&
                ongRepository.existsByCnpjAndIdNot(cnpj, ong.getId())) {

            throw new RuntimeException(
                    "Este CNPJ já pertence a outra ONG.");
        }

        boolean enderecoAlterado = enderecoFoiAlterado(ong, dto);

        preencherDadosInstitucionais(ong, dto);

        if (enderecoAlterado) {
            atualizarCoordenadas(ong);
        }

        ong.setEmailInstitucional(emailInstitucional);
        ong.setCnpj(cnpj);

        Ong ongAtualizada = ongRepository.save(ong);

        return new OngRespostaDTO(ongAtualizada);
    }

    // Exclui definitivamente a ONG e a conta do responsável.
    @Transactional
    public void desativarMinhaOng(Usuario usuarioAutenticado) {

        Ong ong = obterOngDoResponsavel(usuarioAutenticado);

        Usuario responsavel = usuarioRepository
                .findById(usuarioAutenticado.getId())
                .orElseThrow(() ->
                        new RuntimeException("Usuário não encontrado."));

        // Desvincula antes de excluir para evitar conflito de referência em memória/JPA.
        responsavel.setOng(null);
        usuarioRepository.saveAndFlush(responsavel);

        ongRepository.delete(ong);
        ongRepository.flush();

        usuarioRepository.delete(responsavel);
        usuarioRepository.flush();
    }

    // Confere se o usuário pode gerenciar a ONG.
    private Ong obterOngDoResponsavel(Usuario usuarioAutenticado) {

        if (usuarioAutenticado == null) {
            throw new RuntimeException(
                    "Usuário não autenticado.");
        }

        Usuario responsavel = usuarioRepository
                .findById(usuarioAutenticado.getId())
                .orElseThrow(() ->
                        new RuntimeException("Usuário não encontrado."));

        if (!Boolean.TRUE.equals(responsavel.getAtivo())) {
            throw new RuntimeException(
                    "Esta conta está desativada.");
        }

        if (responsavel.getTipoUsuario()
                != TipoUsuario.RESPONSAVEL_ONG) {

            throw new RuntimeException(
                    "Somente responsáveis de ONGs podem realizar esta operação.");
        }

        Ong ong = responsavel.getOng();

        if (ong == null || !Boolean.TRUE.equals(ong.getAtivo())) {
            throw new RuntimeException(
                    "Não existe uma ONG ativa vinculada a esta conta.");
        }

        return ong;
    }

    // Preenche os dados durante o cadastro.
    private void preencherDadosInstitucionais(
            Ong ong,
            OngCadastroDTO dto) {

        ong.setNome(dto.getNome().trim());
        ong.setDescricao(dto.getDescricao().trim());
        ong.setWhatsapp(dto.getWhatsapp().trim());
        ong.setCep(dto.getCep().trim());

        ong.setEstado(
                dto.getEstado().trim().toUpperCase(Locale.ROOT));

        ong.setCidade(dto.getCidade().trim());
        ong.setBairro(dto.getBairro().trim());
        ong.setRua(dto.getRua().trim());
        ong.setNumero(dto.getNumero().trim());

        ong.setComplemento(
                normalizarTextoOpcional(dto.getComplemento()));

        ong.setLogoUrl(
                normalizarTextoOpcional(dto.getLogoUrl()));
    }

    // Preenche os dados durante a atualização.
    private void preencherDadosInstitucionais(
            Ong ong,
            OngAtualizacaoDTO dto) {

        ong.setNome(dto.getNome().trim());
        ong.setDescricao(dto.getDescricao().trim());
        ong.setWhatsapp(dto.getWhatsapp().trim());
        ong.setCep(dto.getCep().trim());

        ong.setEstado(
                dto.getEstado().trim().toUpperCase(Locale.ROOT));

        ong.setCidade(dto.getCidade().trim());
        ong.setBairro(dto.getBairro().trim());
        ong.setRua(dto.getRua().trim());
        ong.setNumero(dto.getNumero().trim());

        ong.setComplemento(
                normalizarTextoOpcional(dto.getComplemento()));

        ong.setLogoUrl(
                normalizarTextoOpcional(dto.getLogoUrl()));
    }

    // Verifica se algum campo do endereço foi alterado.
    private boolean enderecoFoiAlterado(
            Ong ong,
            OngAtualizacaoDTO dto) {

        return !Objects.equals(ong.getCep(), dto.getCep())
                || !Objects.equals(ong.getEstado(), dto.getEstado())
                || !Objects.equals(ong.getCidade(), dto.getCidade())
                || !Objects.equals(ong.getBairro(), dto.getBairro())
                || !Objects.equals(ong.getRua(), dto.getRua())
                || !Objects.equals(ong.getNumero(), dto.getNumero());
    }

    // Busca as coordenadas do endereço da ONG.
    private void atualizarCoordenadas(Ong ong) {

        geocodificacaoService.localizar(
                ong.getRua(),
                ong.getNumero(),
                ong.getBairro(),
                ong.getCidade(),
                ong.getEstado(),
                ong.getCep()
        ).ifPresent(coordenadas -> {
            ong.setLatitude(coordenadas.latitude());
            ong.setLongitude(coordenadas.longitude());
        });
    }

    private String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizarCnpj(String cnpj) {

        if (cnpj == null || cnpj.isBlank()) {
            return null;
        }

        return cnpj.trim();
    }

    private String normalizarTextoOpcional(String texto) {

        if (texto == null || texto.isBlank()) {
            return null;
        }

        return texto.trim();
    }
}