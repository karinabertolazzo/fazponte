
package br.com.fazponte.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import br.com.fazponte.dto.AtividadeVoluntariaRespostaDTO;
import br.com.fazponte.entity.AtividadeVoluntaria;
import br.com.fazponte.service.AtividadeVoluntariaService;

@RestController
@RequestMapping("/api/atividades-voluntarias")
@CrossOrigin(origins = "http://localhost:5173")
public class AtividadeVoluntariaController {

    private final AtividadeVoluntariaService atividadeService;

    public AtividadeVoluntariaController(
            AtividadeVoluntariaService atividadeService) {
        this.atividadeService = atividadeService;
    }

    @GetMapping
    public ResponseEntity<List<AtividadeVoluntariaRespostaDTO>> listarTodas() {

        List<AtividadeVoluntariaRespostaDTO> atividades =
                atividadeService.listarTodas()
                .stream()
                .map(AtividadeVoluntariaRespostaDTO::new)
                .toList();

        return ResponseEntity.ok(atividades);
    }

    @GetMapping("/campanha/{campanhaId}")
    public ResponseEntity<List<AtividadeVoluntariaRespostaDTO>>
            listarPorCampanha(@PathVariable Long campanhaId) {

        List<AtividadeVoluntariaRespostaDTO> atividades =
                atividadeService.listarPorCampanha(campanhaId)
                .stream()
                .map(AtividadeVoluntariaRespostaDTO::new)
                .toList();

        return ResponseEntity.ok(atividades);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AtividadeVoluntariaRespostaDTO>
            buscarPorId(@PathVariable Long id) {

        AtividadeVoluntaria atividade =
                atividadeService.buscarPorId(id);

        return ResponseEntity.ok(
                new AtividadeVoluntariaRespostaDTO(atividade));
    }

    @PostMapping("/campanha/{campanhaId}")
    public ResponseEntity<AtividadeVoluntariaRespostaDTO> cadastrar(
            @PathVariable Long campanhaId,
            @RequestBody AtividadeVoluntaria atividade) {

        AtividadeVoluntaria novaAtividade =
                atividadeService.cadastrar(atividade, campanhaId);

        return ResponseEntity.ok(
                new AtividadeVoluntariaRespostaDTO(novaAtividade));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AtividadeVoluntariaRespostaDTO> atualizar(
            @PathVariable Long id,
            @RequestBody AtividadeVoluntaria atividade) {

        AtividadeVoluntaria atividadeAtualizada =
                atividadeService.atualizar(id, atividade);

        return ResponseEntity.ok(
                new AtividadeVoluntariaRespostaDTO(atividadeAtualizada));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {

        atividadeService.excluir(id);

        return ResponseEntity.noContent().build();
    }
}
