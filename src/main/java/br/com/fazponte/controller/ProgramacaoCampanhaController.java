
package br.com.fazponte.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import br.com.fazponte.dto.ProgramacaoCampanhaRespostaDTO;
import br.com.fazponte.entity.ProgramacaoCampanha;
import br.com.fazponte.service.ProgramacaoCampanhaService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/programacoes-campanha")
@CrossOrigin(origins = "http://localhost:5173")
public class ProgramacaoCampanhaController {

    private final ProgramacaoCampanhaService programacaoService;

    public ProgramacaoCampanhaController(
            ProgramacaoCampanhaService programacaoService) {

        this.programacaoService = programacaoService;
    }

    @GetMapping("/campanha/{campanhaId}")
    public ResponseEntity<List<ProgramacaoCampanhaRespostaDTO>>
            listarPorCampanha(@PathVariable Long campanhaId) {

        List<ProgramacaoCampanhaRespostaDTO> programacoes =
                programacaoService.listarPorCampanha(campanhaId)
                        .stream()
                        .map(ProgramacaoCampanhaRespostaDTO::new)
                        .toList();

        return ResponseEntity.ok(programacoes);
    }

    @GetMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ProgramacaoCampanhaRespostaDTO> buscarPorId(
            @PathVariable Long id) {

        ProgramacaoCampanha programacao =
                programacaoService.buscarPorId(id);

        return ResponseEntity.ok(
                new ProgramacaoCampanhaRespostaDTO(programacao)
        );
    }

    @PostMapping("/campanha/{campanhaId}")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ProgramacaoCampanhaRespostaDTO> cadastrar(
            @PathVariable Long campanhaId,
            @RequestBody ProgramacaoCampanha dados) {

        ProgramacaoCampanha novaProgramacao =
                programacaoService.cadastrar(dados, campanhaId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ProgramacaoCampanhaRespostaDTO(novaProgramacao));
    }

    @PutMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<ProgramacaoCampanhaRespostaDTO> atualizar(
            @PathVariable Long id,
            @RequestBody ProgramacaoCampanha dados) {

        ProgramacaoCampanha programacaoAtualizada =
                programacaoService.atualizar(id, dados);

        return ResponseEntity.ok(
                new ProgramacaoCampanhaRespostaDTO(programacaoAtualizada)
        );
    }

    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {

        programacaoService.excluir(id);

        return ResponseEntity.noContent().build();
    }
}
