
package br.com.fazponte.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

    @GetMapping
    public ResponseEntity<List<CampanhaRespostaDTO>> listarTodas() {

        List<CampanhaRespostaDTO> campanhas = campanhaService.listarTodas()
                .stream()
                .map(CampanhaRespostaDTO::new)
                .toList();

        return ResponseEntity.ok(campanhas);
    }

    @GetMapping("/ong/{ongId}")
    public ResponseEntity<List<CampanhaRespostaDTO>> listarPorOng(
            @PathVariable Long ongId) {

        List<CampanhaRespostaDTO> campanhas = campanhaService.listarPorOng(ongId)
                .stream()
                .map(CampanhaRespostaDTO::new)
                .toList();

        return ResponseEntity.ok(campanhas);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CampanhaRespostaDTO> buscarPorId(
            @PathVariable Long id) {

        Campanha campanha = campanhaService.buscarPorId(id);

        return ResponseEntity.ok(new CampanhaRespostaDTO(campanha));
    }

    @PostMapping("/ong/{ongId}")
    public ResponseEntity<CampanhaRespostaDTO> cadastrar(
            @PathVariable Long ongId,
            @RequestBody Campanha campanha) {

        Campanha novaCampanha = campanhaService.cadastrar(campanha, ongId);

        return ResponseEntity.ok(new CampanhaRespostaDTO(novaCampanha));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CampanhaRespostaDTO> atualizar(
            @PathVariable Long id,
            @RequestBody Campanha campanha) {

        Campanha campanhaAtualizada = campanhaService.atualizar(id, campanha);

        return ResponseEntity.ok(new CampanhaRespostaDTO(campanhaAtualizada));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {

        campanhaService.excluir(id);

        return ResponseEntity.noContent().build();
    }
}
