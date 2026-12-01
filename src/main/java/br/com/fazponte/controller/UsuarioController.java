
package br.com.fazponte.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import br.com.fazponte.dto.UsuarioAlteracaoSenhaDTO;
import br.com.fazponte.dto.UsuarioAtualizacaoDTO;
import br.com.fazponte.dto.UsuarioCadastroDTO;
import br.com.fazponte.dto.UsuarioRespostaDTO;
import br.com.fazponte.entity.Usuario;
import br.com.fazponte.service.UsuarioService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // Cadastro público de participantes
    @PostMapping
    public ResponseEntity<UsuarioRespostaDTO> cadastrar(
            @Valid @RequestBody UsuarioCadastroDTO dados) {

        Usuario usuario = usuarioService.cadastrar(dados);

        return ResponseEntity.ok(new UsuarioRespostaDTO(usuario));
    }

    // Consulta o perfil do usuário autenticado
    @GetMapping("/me")
    public ResponseEntity<UsuarioRespostaDTO> buscarUsuarioAutenticado(
            @AuthenticationPrincipal Usuario usuario) {

        return ResponseEntity.ok(
                new UsuarioRespostaDTO(usuarioService.buscarUsuarioAtivo(usuario))
        );
    }

    // Atualiza o próprio perfil
    @PutMapping("/me")
    public ResponseEntity<UsuarioRespostaDTO> atualizar(
            @AuthenticationPrincipal Usuario usuario,
            @Valid @RequestBody UsuarioAtualizacaoDTO dados) {

        Usuario atualizado = usuarioService.atualizar(usuario, dados);

        return ResponseEntity.ok(new UsuarioRespostaDTO(atualizado));
    }

    // Altera a própria senha
    @PutMapping("/me/senha")
    public ResponseEntity<Void> alterarSenha(
            @AuthenticationPrincipal Usuario usuario,
            @Valid @RequestBody UsuarioAlteracaoSenhaDTO dados) {

        usuarioService.alterarSenha(usuario, dados);

        return ResponseEntity.noContent().build();
    }

    // Desativa a própria conta
    @DeleteMapping("/me")
    public ResponseEntity<Void> desativarConta(
            @AuthenticationPrincipal Usuario usuario) {

        usuarioService.desativarConta(usuario);

        return ResponseEntity.noContent().build();
    }
}
