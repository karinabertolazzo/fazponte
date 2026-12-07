
package br.com.fazponte.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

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

    // CADASTRO PÚBLICO DE PARTICIPANTES
    @PostMapping
    public ResponseEntity<UsuarioRespostaDTO> cadastrar(
            @Valid @RequestBody UsuarioCadastroDTO dados) {

        Usuario usuario = usuarioService.cadastrar(dados);

        return ResponseEntity.ok(new UsuarioRespostaDTO(usuario));
    }

    // CONSULTA O PERFIL DO USUÁRIO AUTENTICADO
    @GetMapping("/me")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<UsuarioRespostaDTO> buscarUsuarioAutenticado(
            @AuthenticationPrincipal Usuario usuario) {

        return ResponseEntity.ok(
                new UsuarioRespostaDTO(
                        usuarioService.buscarUsuarioAtivo(usuario)
                )
        );
    }

    // ATUALIZA O PRÓPRIO PERFIL
    @PutMapping("/me")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<UsuarioRespostaDTO> atualizar(
            @AuthenticationPrincipal Usuario usuario,
            @Valid @RequestBody UsuarioAtualizacaoDTO dados) {

        Usuario atualizado = usuarioService.atualizar(usuario, dados);

        return ResponseEntity.ok(new UsuarioRespostaDTO(atualizado));
    }

    // ALTERA A PRÓPRIA SENHA
    @PutMapping("/me/senha")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> alterarSenha(
            @AuthenticationPrincipal Usuario usuario,
            @Valid @RequestBody UsuarioAlteracaoSenhaDTO dados) {

        usuarioService.alterarSenha(usuario, dados);

        return ResponseEntity.noContent().build();
    }

    // DESATIVA A PRÓPRIA CONTA
    @DeleteMapping("/me")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> desativarConta(
            @AuthenticationPrincipal Usuario usuario) {

        usuarioService.desativarConta(usuario);

        return ResponseEntity.noContent().build();
    }
}
