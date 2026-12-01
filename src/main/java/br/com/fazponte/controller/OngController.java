
package br.com.fazponte.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.fazponte.dto.OngAtualizacaoDTO;
import br.com.fazponte.dto.OngCadastroDTO;
import br.com.fazponte.dto.OngRespostaDTO;
import br.com.fazponte.entity.Usuario;
import br.com.fazponte.service.OngService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/ongs")
public class OngController {

    private final OngService ongService;

    public OngController(OngService ongService) {
        this.ongService = ongService;
    }

    // Consulta pública: lista ONGs ativas.
    @GetMapping
    public ResponseEntity<List<OngRespostaDTO>> listarTodas() {

        return ResponseEntity.ok(
                ongService.listarTodas());
    }

    // Consulta pública: busca uma ONG pelo ID numérico.
    @GetMapping("/{id:[0-9]+}")
    public ResponseEntity<OngRespostaDTO> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                ongService.buscarPorId(id));
    }

    // Cadastro público de ONG e responsável.
    @PostMapping
    public ResponseEntity<OngRespostaDTO> cadastrar(
            @Valid @RequestBody OngCadastroDTO dto) {

        OngRespostaDTO resposta = ongService.cadastrar(dto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(resposta);
    }

    // Consulta a ONG do responsável autenticado.
    @GetMapping("/minha")
    @PreAuthorize("hasRole('RESPONSAVEL_ONG')")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<OngRespostaDTO> buscarMinhaOng(
            @AuthenticationPrincipal Usuario usuario) {

        return ResponseEntity.ok(
                ongService.buscarMinhaOng(usuario));
    }

    // Atualiza somente a ONG vinculada ao responsável.
    @PutMapping("/minha")
    @PreAuthorize("hasRole('RESPONSAVEL_ONG')")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<OngRespostaDTO> atualizarMinhaOng(
            @AuthenticationPrincipal Usuario usuario,
            @Valid @RequestBody OngAtualizacaoDTO dto) {

        return ResponseEntity.ok(
                ongService.atualizarMinhaOng(usuario, dto));
    }

    // Desativa a ONG do responsável autenticado.
    @DeleteMapping("/minha")
    @PreAuthorize("hasRole('RESPONSAVEL_ONG')")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> desativarMinhaOng(
            @AuthenticationPrincipal Usuario usuario) {

        ongService.desativarMinhaOng(usuario);

        return ResponseEntity.noContent().build();
    }
}
