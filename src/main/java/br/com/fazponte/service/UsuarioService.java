
package br.com.fazponte.service;

import java.util.List;
import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.fazponte.dto.UsuarioAlteracaoSenhaDTO;
import br.com.fazponte.dto.UsuarioAtualizacaoDTO;
import br.com.fazponte.dto.UsuarioCadastroDTO;
import br.com.fazponte.entity.Usuario;
import br.com.fazponte.enums.TipoUsuario;
import br.com.fazponte.repository.UsuarioRepository;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Usuário não encontrado."));
    }

    @Transactional(readOnly = true)
    public Usuario buscarUsuarioAtivo(Usuario usuarioAutenticado) {

        Usuario usuario = buscarPorId(usuarioAutenticado.getId());

        if (!Boolean.TRUE.equals(usuario.getAtivo())) {
            throw new RuntimeException("Esta conta está desativada.");
        }

        return usuario;
    }

    @Transactional
    public Usuario cadastrar(UsuarioCadastroDTO dados) {

        String email = normalizarEmail(dados.getEmailAcesso());

        if (usuarioRepository.existsByEmailAcesso(email)) {
            throw new RuntimeException("Este e-mail já está cadastrado.");
        }

        Usuario usuario = new Usuario();

        usuario.setNomeCompleto(dados.getNomeCompleto().trim());
        usuario.setEmailAcesso(email);
        usuario.setSenhaHash(passwordEncoder.encode(dados.getSenha()));

        // Cadastro público nunca permite escolher o tipo de usuário.
        usuario.setTipoUsuario(TipoUsuario.PARTICIPANTE);
        usuario.setAtivo(true);

        return usuarioRepository.save(usuario);
    }

    @Transactional
    public Usuario salvar(Usuario usuario) {
        return usuarioRepository.save(usuario);
    }

    @Transactional(readOnly = true)
    public boolean emailJaCadastrado(String emailAcesso) {
        return usuarioRepository.existsByEmailAcesso(
                normalizarEmail(emailAcesso));
    }

    @Transactional
    public Usuario atualizar(
            Usuario usuarioAutenticado,
            UsuarioAtualizacaoDTO dados) {

        Usuario usuario = buscarUsuarioAtivo(usuarioAutenticado);

        String novoEmail = normalizarEmail(dados.getEmailAcesso());

        boolean emailAlterado = !usuario.getEmailAcesso()
                .equalsIgnoreCase(novoEmail);

        if (emailAlterado &&
                usuarioRepository.existsByEmailAcesso(novoEmail)) {

            throw new RuntimeException("Este e-mail já está cadastrado.");
        }

        usuario.setNomeCompleto(dados.getNomeCompleto().trim());
        usuario.setEmailAcesso(novoEmail);

                // Foto: não enviada = mantém; texto vazio = remove; com endereço = troca.
        if (dados.getFotoUrl() != null) {
            String foto = dados.getFotoUrl().trim();
            usuario.setFotoUrl(foto.isEmpty() ? null : foto);
        }

        return usuarioRepository.save(usuario);
    }

    @Transactional
    public void alterarSenha(
            Usuario usuarioAutenticado,
            UsuarioAlteracaoSenhaDTO dados) {

        Usuario usuario = buscarUsuarioAtivo(usuarioAutenticado);

        if (!passwordEncoder.matches(
                dados.getSenhaAtual(), usuario.getSenhaHash())) {

            throw new RuntimeException("A senha atual está incorreta.");
        }

        if (passwordEncoder.matches(
                dados.getNovaSenha(), usuario.getSenhaHash())) {

            throw new RuntimeException(
                    "A nova senha deve ser diferente da atual.");
        }

        usuario.setSenhaHash(
                passwordEncoder.encode(dados.getNovaSenha()));

        usuarioRepository.save(usuario);
    }

    @Transactional
    public void desativarConta(Usuario usuarioAutenticado) {

        Usuario usuario = buscarUsuarioAtivo(usuarioAutenticado);

        usuario.setAtivo(false);

        usuarioRepository.save(usuario);
    }

    private String normalizarEmail(String email) {

        if (email == null || email.isBlank()) {
            throw new RuntimeException("O e-mail é obrigatório.");
        }

        return email.trim().toLowerCase(Locale.ROOT);
    }
}
