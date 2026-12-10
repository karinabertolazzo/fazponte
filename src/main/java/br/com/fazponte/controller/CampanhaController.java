package br.com.fazponte.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import br.com.fazponte.dto.CampanhaCadastroDTO;
import br.com.fazponte.dto.CampanhaRespostaDTO;
import br.com.fazponte.entity.Campanha;
import br.com.fazponte.service.CampanhaService;

@RestController
@RequestMapping("/api/campanhas")
@CrossOrigin(origins = "http://localhost:5173")
public class CampanhaController {

    private final CampanhaService campanhaService;

    public CampanhaController(CampanhaService campanhaService) {
        this.campanhaService = campanhaService;
    }

    // CONSULTA PÚBLICA DE TODAS AS CAMPANHAS
    @GetMapping
    public ResponseEntity<List<CampanhaRespostaDTO>> listarTodas() {

        List<CampanhaRespostaDTO> campanhas = campanhaService.listarTodas()
                .stream()
                .map(CampanhaRespostaDTO::new)
                .toList();

        return ResponseEntity.ok(campanhas);
    }

    // CONSULTA PÚBLICA DAS CAMPANHAS DE UMA ONG
    @GetMapping("/ong/{ongId}")
    public ResponseEntity<List<CampanhaRespostaDTO>> listarPorOng(
            @PathVariable Long ongId) {

        List<CampanhaRespostaDTO> campanhas = campanhaService.listarPorOng(ongId)
                .stream()
                .map(CampanhaRespostaDTO::new)
                .toList();

        return ResponseEntity.ok(campanhas);
    }

    // CONSULTA PÚBLICA DE UMA CAMPANHA ESPECÍFICA
    @GetMapping("/{id}")
    public ResponseEntity<CampanhaRespostaDTO> buscarPorId(
            @PathVariable Long id) {

        Campanha campanha = campanhaService.buscarPorId(id);

        return ResponseEntity.ok(new CampanhaRespostaDTO(campanha));
    }

    // CADASTRO DE CAMPANHA
    @PostMapping("/ong/{ongId}")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<CampanhaRespostaDTO> cadastrar(
            @PathVariable Long ongId,
            @RequestBody CampanhaCadastroDTO dados) {

        Campanha novaCampanha = campanhaService.cadastrar(dados, ongId);

        return ResponseEntity.ok(new CampanhaRespostaDTO(novaCampanha));
    }

    // ATUALIZAÇÃO DE CAMPANHA (mesmo DTO e mesmas validações do cadastro)
    @PutMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<CampanhaRespostaDTO> atualizar(
            @PathVariable Long id,
            @RequestBody CampanhaCadastroDTO dados) {

        Campanha campanhaAtualizada = campanhaService.atualizar(id, dados);

        return ResponseEntity.ok(new CampanhaRespostaDTO(campanhaAtualizada));
    }

    // EXCLUSÃO DE CAMPANHA
    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {

        campanhaService.excluir(id);

        return ResponseEntity.noContent().build();
    }

    // CONSULTA AUTENTICADA DAS CAMPANHAS DA PRÓPRIA ONG
    @GetMapping("/minhas")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<List<CampanhaRespostaDTO>> listarMinhasCampanhas() {

        List<CampanhaRespostaDTO> campanhas = campanhaService.listarMinhasCampanhas()
                .stream()
                .map(CampanhaRespostaDTO::new)
                .toList();

        return ResponseEntity.ok(campanhas);
    }

    // UMA CAMPANHA DA PRÓPRIA ONG (inclusive desativada) - tela de edição
    @GetMapping("/minhas/{id}")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<CampanhaRespostaDTO> buscarMinhaPorId(
            @PathVariable Long id) {

        Campanha campanha = campanhaService.buscarMinhaPorId(id);

        return ResponseEntity.ok(new CampanhaRespostaDTO(campanha));
    }

    // DESATIVAR CAMPANHA (sai da lista pública, continua no painel)
    @PatchMapping("/{id}/desativar")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<CampanhaRespostaDTO> desativar(
            @PathVariable Long id) {

        Campanha campanha = campanhaService.desativar(id);

        return ResponseEntity.ok(new CampanhaRespostaDTO(campanha));
    }

    // ATIVAR CAMPANHA DESATIVADA
    @PatchMapping("/{id}/ativar")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<CampanhaRespostaDTO> ativar(
            @PathVariable Long id) {

        Campanha campanha = campanhaService.ativar(id);

        return ResponseEntity.ok(new CampanhaRespostaDTO(campanha));
    }

    // PUBLICAÇÃO DE CAMPANHA (só para campanhas antigas em rascunho)
    @PatchMapping("/{id}/publicar")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<CampanhaRespostaDTO> publicar(
            @PathVariable Long id) {

        Campanha campanhaPublicada = campanhaService.publicar(id);

        return ResponseEntity.ok(new CampanhaRespostaDTO(campanhaPublicada));
    }
}