package br.com.fazponte.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import br.com.fazponte.dto.LoginDTO;
import br.com.fazponte.dto.LoginRespostaDTO;
import br.com.fazponte.entity.Usuario;
import br.com.fazponte.repository.UsuarioRepository;
import br.com.fazponte.security.JwtService;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public LoginRespostaDTO login(LoginDTO dados) {

        String email = dados.getEmailAcesso() == null
                ? ""
                : dados.getEmailAcesso().trim();

        // Mesma mensagem para e-mail inexistente e senha errada,
        // para não revelar quais e-mails estão cadastrados.
        Usuario usuario = usuarioRepository
                .findByEmailAcesso(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "E-mail ou senha inválidos."));

        if (!passwordEncoder.matches(
                dados.getSenha(),
                usuario.getSenhaHash())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "E-mail ou senha inválidos.");
        }

        if (!Boolean.TRUE.equals(usuario.getAtivo())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Esta conta está desativada.");
        }

        String token = jwtService.gerarToken(usuario);

        Long ongId = usuario.getOng() != null
                ? usuario.getOng().getId()
                : null;

        return new LoginRespostaDTO(
                token,
                usuario.getId(),
                ongId,
                usuario.getNomeCompleto(),
                usuario.getEmailAcesso(),
                usuario.getTipoUsuario().name()
        );
    }
}