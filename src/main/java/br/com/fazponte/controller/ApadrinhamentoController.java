
package br.com.fazponte.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.fazponte.dto.ApadrinhamentoRespostaDTO;
import br.com.fazponte.entity.Apadrinhamento;
import br.com.fazponte.service.ApadrinhamentoService;

@RestController
@RequestMapping("/api/apadrinhamentos")
@CrossOrigin(origins = "http://localhost:5173")
public class ApadrinhamentoController {

    private final ApadrinhamentoService apadrinhamentoService;

    public ApadrinhamentoController(
            ApadrinhamentoService apadrinhamentoService) {

        this.apadrinhamentoService = apadrinhamentoService;
    }

    @GetMapping
    public ResponseEntity<List<ApadrinhamentoRespostaDTO>> listarTodos() {

        List<ApadrinhamentoRespostaDTO> apadrinhamentos =
                apadrinhamentoService.listarTodos()
                        .stream()
                        .map(ApadrinhamentoRespostaDTO::new)
                        .toList();

        return ResponseEntity.ok(apadrinhamentos);
    }

    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<ApadrinhamentoRespostaDTO>> listarPorUsuario(
            @PathVariable Long usuarioId) {

        List<ApadrinhamentoRespostaDTO> apadrinhamentos =
                apadrinhamentoService.listarPorUsuario(usuarioId)
                        .stream()
                        .map(ApadrinhamentoRespostaDTO::new)
                        .toList();

        return ResponseEntity.ok(apadrinhamentos);
    }

    @GetMapping("/cartinha/{cartinhaId}")
    public ResponseEntity<List<ApadrinhamentoRespostaDTO>> listarPorCartinha(
            @PathVariable Long cartinhaId) {

        List<ApadrinhamentoRespostaDTO> apadrinhamentos =
                apadrinhamentoService.listarPorCartinha(cartinhaId)
                        .stream()
                        .map(ApadrinhamentoRespostaDTO::new)
                        .toList();

        return ResponseEntity.ok(apadrinhamentos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApadrinhamentoRespostaDTO> buscarPorId(
            @PathVariable Long id) {

        Apadrinhamento apadrinhamento =
                apadrinhamentoService.buscarPorId(id);

        return ResponseEntity.ok(
                new ApadrinhamentoRespostaDTO(apadrinhamento));
    }

    @PostMapping("/cartinha/{cartinhaId}/usuario/{usuarioId}")
    public ResponseEntity<ApadrinhamentoRespostaDTO> cadastrar(
            @PathVariable Long cartinhaId,
            @PathVariable Long usuarioId) {

        Apadrinhamento apadrinhamento =
                apadrinhamentoService.cadastrar(cartinhaId, usuarioId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApadrinhamentoRespostaDTO(apadrinhamento));
    }

    @PutMapping("/{id}/cancelar/usuario/{usuarioId}")
    public ResponseEntity<ApadrinhamentoRespostaDTO> cancelar(
            @PathVariable Long id,
            @PathVariable Long usuarioId) {

        Apadrinhamento apadrinhamento =
                apadrinhamentoService.cancelar(id, usuarioId);

        return ResponseEntity.ok(
                new ApadrinhamentoRespostaDTO(apadrinhamento));
    }

    @PutMapping("/{id}/confirmar-entrega/ong/{ongId}")
    public ResponseEntity<ApadrinhamentoRespostaDTO> confirmarEntrega(
            @PathVariable Long id,
            @PathVariable Long ongId) {

        Apadrinhamento apadrinhamento =
                apadrinhamentoService.confirmarEntrega(id, ongId);

        return ResponseEntity.ok(
                new ApadrinhamentoRespostaDTO(apadrinhamento));
    }
}
