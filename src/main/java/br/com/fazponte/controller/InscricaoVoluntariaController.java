
package br.com.fazponte.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import br.com.fazponte.dto.InscricaoVoluntariaRespostaDTO;
import br.com.fazponte.entity.InscricaoVoluntaria;
import br.com.fazponte.service.InscricaoVoluntariaService;

@RestController
@RequestMapping("/api/inscricoes-voluntarias")
@CrossOrigin(origins = "http://localhost:5173")
public class InscricaoVoluntariaController {

    private final InscricaoVoluntariaService inscricaoService;

    public InscricaoVoluntariaController(
            InscricaoVoluntariaService inscricaoService) {
        this.inscricaoService = inscricaoService;
    }

    @GetMapping
    public ResponseEntity<List<InscricaoVoluntariaRespostaDTO>> listarTodas() {
        List<InscricaoVoluntariaRespostaDTO> inscricoes =
                inscricaoService.listarTodas()
                        .stream()
                        .map(InscricaoVoluntariaRespostaDTO::new)
                        .toList();

        return ResponseEntity.ok(inscricoes);
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<InscricaoVoluntariaRespostaDTO>> listarPorUsuario(
            @PathVariable Long usuarioId) {

        List<InscricaoVoluntariaRespostaDTO> inscricoes =
                inscricaoService.listarPorUsuario(usuarioId)
                        .stream()
                        .map(InscricaoVoluntariaRespostaDTO::new)
                        .toList();

        return ResponseEntity.ok(inscricoes);
    }

    @GetMapping("/atividade/{atividadeId}")
    public ResponseEntity<List<InscricaoVoluntariaRespostaDTO>> listarPorAtividade(
            @PathVariable Long atividadeId) {

        List<InscricaoVoluntariaRespostaDTO> inscricoes =
                inscricaoService.listarPorAtividade(atividadeId)
                        .stream()
                        .map(InscricaoVoluntariaRespostaDTO::new)
                        .toList();

        return ResponseEntity.ok(inscricoes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<InscricaoVoluntariaRespostaDTO> buscarPorId(
            @PathVariable Long id) {

        InscricaoVoluntaria inscricao = inscricaoService.buscarPorId(id);

        return ResponseEntity.ok(
                new InscricaoVoluntariaRespostaDTO(inscricao));
    }

    @PostMapping("/atividade/{atividadeId}/usuario/{usuarioId}")
    public ResponseEntity<InscricaoVoluntariaRespostaDTO> cadastrar(
            @PathVariable Long atividadeId,
            @PathVariable Long usuarioId) {

        InscricaoVoluntaria inscricao =
                inscricaoService.cadastrar(atividadeId, usuarioId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new InscricaoVoluntariaRespostaDTO(inscricao));
    }

    @PutMapping("/{id}/responder/ong/{ongId}")
    public ResponseEntity<InscricaoVoluntariaRespostaDTO> responderInscricao(
            @PathVariable Long id,
            @PathVariable Long ongId,
            @RequestParam String status) {

        InscricaoVoluntaria inscricao =
                inscricaoService.responderInscricao(id, ongId, status);

        return ResponseEntity.ok(
                new InscricaoVoluntariaRespostaDTO(inscricao));
    }
}
