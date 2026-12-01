
package br.com.fazponte.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import br.com.fazponte.dto.OngCadastroDTO;
import br.com.fazponte.dto.OngRespostaDTO;
import br.com.fazponte.entity.Ong;
import br.com.fazponte.service.OngService;

@RestController
@RequestMapping("/api/ongs")
@CrossOrigin(origins = "http://localhost:5173")
public class OngController {

    private final OngService ongService;

    public OngController(OngService ongService) {
        this.ongService = ongService;
    }

    @GetMapping
    public ResponseEntity<List<OngRespostaDTO>> listarTodas() {

        List<OngRespostaDTO> ongs = ongService.listarTodas()
                .stream()
                .map(OngRespostaDTO::new)
                .toList();

        return ResponseEntity.ok(ongs);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OngRespostaDTO> buscarPorId(
            @PathVariable Long id) {

        Ong ong = ongService.buscarPorId(id);

        return ResponseEntity.ok(new OngRespostaDTO(ong));
    }

    @PostMapping
    public ResponseEntity<OngRespostaDTO> cadastrar(
            @Valid @RequestBody OngCadastroDTO dados) {

        Ong ong = ongService.cadastrar(dados);

        return ResponseEntity.ok(new OngRespostaDTO(ong));
    }

    @PutMapping("/{id}")
    public ResponseEntity<OngRespostaDTO> atualizar(
            @PathVariable Long id,
            @RequestBody Ong ong) {

        Ong ongExistente = ongService.buscarPorId(id);

        ongExistente.setNome(ong.getNome());
        ongExistente.setDescricao(ong.getDescricao());
        ongExistente.setCnpj(ong.getCnpj());
        ongExistente.setEmailInstitucional(ong.getEmailInstitucional());
        ongExistente.setWhatsapp(ong.getWhatsapp());
        ongExistente.setCep(ong.getCep());
        ongExistente.setEstado(ong.getEstado());
        ongExistente.setCidade(ong.getCidade());
        ongExistente.setBairro(ong.getBairro());
        ongExistente.setRua(ong.getRua());
        ongExistente.setNumero(ong.getNumero());
        ongExistente.setComplemento(ong.getComplemento());
        ongExistente.setLogoUrl(ong.getLogoUrl());
        ongExistente.setLatitude(ong.getLatitude());
        ongExistente.setLongitude(ong.getLongitude());

        Ong ongAtualizada = ongService.salvar(ongExistente);

        return ResponseEntity.ok(new OngRespostaDTO(ongAtualizada));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {

        ongService.excluir(id);

        return ResponseEntity.noContent().build();
    }
}
