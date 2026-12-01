
package br.com.fazponte.service;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.fazponte.dto.UsuarioCadastroDTO;
import br.com.fazponte.entity.TipoUsuario;
import br.com.fazponte.entity.Usuario;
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
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado."));
    }

    @Transactional
    public Usuario cadastrar(UsuarioCadastroDTO dados) {

        if (usuarioRepository.existsByEmailAcesso(dados.getEmailAcesso())) {
            throw new RuntimeException("Este e-mail já está cadastrado.");
        }

        Usuario usuario = new Usuario();

        usuario.setNomeCompleto(dados.getNomeCompleto());
        usuario.setEmailAcesso(dados.getEmailAcesso());
        usuario.setSenhaHash(passwordEncoder.encode(dados.getSenha()));
        usuario.setTipoUsuario(TipoUsuario.PARTICIPANTE);

        return usuarioRepository.save(usuario);
    }

    @Transactional
    public Usuario salvar(Usuario usuario) {
        return usuarioRepository.save(usuario);
    }

    @Transactional(readOnly = true)
    public boolean emailJaCadastrado(String emailAcesso) {
        return usuarioRepository.existsByEmailAcesso(emailAcesso);
    }

    @Transactional
    public void excluir(Long id) {
        Usuario usuario = buscarPorId(id);
        usuario.setAtivo(false);
        usuarioRepository.save(usuario);
    }
}
