
package br.com.fazponte.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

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

    // Consulta pública de todas as campanhas
    @GetMapping
    public ResponseEntity<List<CampanhaRespostaDTO>> listarTodas() {

        List<CampanhaRespostaDTO> campanhas = campanhaService.listarTodas()
                .stream()
                .map(CampanhaRespostaDTO::new)
                .toList();

        return ResponseEntity.ok(campanhas);
    }

    // Consulta pública das campanhas de uma ONG
    @GetMapping("/ong/{ongId}")
    public ResponseEntity<List<CampanhaRespostaDTO>> listarPorOng(
            @PathVariable Long ongId) {

        List<CampanhaRespostaDTO> campanhas = campanhaService.listarPorOng(ongId)
                .stream()
                .map(CampanhaRespostaDTO::new)
                .toList();

        return ResponseEntity.ok(campanhas);
    }

    // Consulta pública de uma campanha específica
    @GetMapping("/{id}")
    public ResponseEntity<CampanhaRespostaDTO> buscarPorId(
            @PathVariable Long id) {

        Campanha campanha = campanhaService.buscarPorId(id);

        return ResponseEntity.ok(new CampanhaRespostaDTO(campanha));
    }

    // Cadastro de campanha - exige autenticação JWT
    @PostMapping("/ong/{ongId}")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<CampanhaRespostaDTO> cadastrar(
            @PathVariable Long ongId,
            @RequestBody Campanha campanha) {

        Campanha novaCampanha = campanhaService.cadastrar(campanha, ongId);

        return ResponseEntity.ok(new CampanhaRespostaDTO(novaCampanha));
    }

    // Atualização de campanha - exige autenticação JWT
    @PutMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<CampanhaRespostaDTO> atualizar(
            @PathVariable Long id,
            @RequestBody Campanha campanha) {

        Campanha campanhaAtualizada = campanhaService.atualizar(id, campanha);

        return ResponseEntity.ok(new CampanhaRespostaDTO(campanhaAtualizada));
    }

    // Exclusão de campanha - exige autenticação JWT
    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {

        campanhaService.excluir(id);

        return ResponseEntity.noContent().build();
    }

    // Consulta autenticada das campanhas da própria ONG
@GetMapping("/minhas")
@SecurityRequirement(name = "bearerAuth")
public ResponseEntity<List<CampanhaRespostaDTO>> listarMinhasCampanhas() {

    List<CampanhaRespostaDTO> campanhas = campanhaService.listarMinhasCampanhas()
            .stream()
            .map(CampanhaRespostaDTO::new)
            .toList();

    return ResponseEntity.ok(campanhas);
}

// Publicação de campanha - exige autenticação JWT
@PatchMapping("/{id}/publicar")
@SecurityRequirement(name = "bearerAuth")
public ResponseEntity<CampanhaRespostaDTO> publicar(
        @PathVariable Long id) {

    Campanha campanhaPublicada = campanhaService.publicar(id);

    return ResponseEntity.ok(new CampanhaRespostaDTO(campanhaPublicada));
}
}
