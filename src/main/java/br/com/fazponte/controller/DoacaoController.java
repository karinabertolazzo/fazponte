
package br.com.fazponte.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import br.com.fazponte.dto.DoacaoRespostaDTO;
import br.com.fazponte.entity.Doacao;
import br.com.fazponte.service.DoacaoService;

@RestController
@RequestMapping("/api/doacoes")
@CrossOrigin(origins = "http://localhost:5173")
public class DoacaoController {

    private final DoacaoService doacaoService;

    public DoacaoController(DoacaoService doacaoService) {
        this.doacaoService = doacaoService;
    }

    @GetMapping
    public ResponseEntity<List<DoacaoRespostaDTO>> listarTodas() {
        List<DoacaoRespostaDTO> doacoes = doacaoService.listarTodas()
                .stream()
                .map(DoacaoRespostaDTO::new)
                .toList();

        return ResponseEntity.ok(doacoes);
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<DoacaoRespostaDTO>> listarPorUsuario(
            @PathVariable Long usuarioId) {

        List<DoacaoRespostaDTO> doacoes = doacaoService
                .listarPorUsuario(usuarioId)
                .stream()
                .map(DoacaoRespostaDTO::new)
                .toList();

        return ResponseEntity.ok(doacoes);
    }

    @GetMapping("/necessidade/{necessidadeId}")
    public ResponseEntity<List<DoacaoRespostaDTO>> listarPorNecessidade(
            @PathVariable Long necessidadeId) {

        List<DoacaoRespostaDTO> doacoes = doacaoService
                .listarPorNecessidade(necessidadeId)
                .stream()
                .map(DoacaoRespostaDTO::new)
                .toList();

        return ResponseEntity.ok(doacoes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DoacaoRespostaDTO> buscarPorId(
            @PathVariable Long id) {

        Doacao doacao = doacaoService.buscarPorId(id);

        return ResponseEntity.ok(new DoacaoRespostaDTO(doacao));
    }

    @PostMapping("/necessidade/{necessidadeId}/usuario/{usuarioId}")
    public ResponseEntity<DoacaoRespostaDTO> cadastrar(
            @PathVariable Long necessidadeId,
            @PathVariable Long usuarioId,
            @RequestBody Doacao doacao) {

        Doacao novaDoacao = doacaoService.cadastrar(
                doacao, necessidadeId, usuarioId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new DoacaoRespostaDTO(novaDoacao));
    }

    @PutMapping("/{id}/confirmar/ong/{ongId}")
    public ResponseEntity<DoacaoRespostaDTO> confirmarRecebimento(
            @PathVariable Long id,
            @PathVariable Long ongId) {

        Doacao doacao = doacaoService.confirmarRecebimento(id, ongId);

        return ResponseEntity.ok(new DoacaoRespostaDTO(doacao));
    }
}
