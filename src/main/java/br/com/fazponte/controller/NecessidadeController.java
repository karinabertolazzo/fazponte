
package br.com.fazponte.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import br.com.fazponte.dto.NecessidadeRespostaDTO;
import br.com.fazponte.entity.Necessidade;
import br.com.fazponte.service.NecessidadeService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/necessidades")
@CrossOrigin(origins = "http://localhost:5173")
public class NecessidadeController {

    private final NecessidadeService necessidadeService;

    public NecessidadeController(NecessidadeService necessidadeService) {
        this.necessidadeService = necessidadeService;
    }

    @GetMapping
    public ResponseEntity<List<NecessidadeRespostaDTO>> listarTodas() {

        List<NecessidadeRespostaDTO> necessidades =
                necessidadeService.listarTodas()
                        .stream()
                        .map(NecessidadeRespostaDTO::new)
                        .toList();

        return ResponseEntity.ok(necessidades);
    }

    @GetMapping("/campanha/{campanhaId}")
    public ResponseEntity<List<NecessidadeRespostaDTO>> listarPorCampanha(
            @PathVariable Long campanhaId) {

        List<NecessidadeRespostaDTO> necessidades =
                necessidadeService.listarPorCampanha(campanhaId)
                        .stream()
                        .map(NecessidadeRespostaDTO::new)
                        .toList();

        return ResponseEntity.ok(necessidades);
    }

    @GetMapping("/{id}")
    public ResponseEntity<NecessidadeRespostaDTO> buscarPorId(
            @PathVariable Long id) {

        Necessidade necessidade = necessidadeService.buscarPorId(id);

        return ResponseEntity.ok(new NecessidadeRespostaDTO(necessidade));
    }

    @PostMapping("/campanha/{campanhaId}")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<NecessidadeRespostaDTO> cadastrar(
            @PathVariable Long campanhaId,
            @RequestBody Necessidade necessidade) {

        Necessidade novaNecessidade =
                necessidadeService.cadastrar(necessidade, campanhaId);

        return ResponseEntity.ok(new NecessidadeRespostaDTO(novaNecessidade));
    }

    @PutMapping("/{id}")
    public ResponseEntity<NecessidadeRespostaDTO> atualizar(
            @PathVariable Long id,
            @RequestBody Necessidade necessidade) {

        Necessidade necessidadeAtualizada =
                necessidadeService.atualizar(id, necessidade);

        return ResponseEntity.ok(
                new NecessidadeRespostaDTO(necessidadeAtualizada));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {

        necessidadeService.excluir(id);

        return ResponseEntity.noContent().build();
    }
}
