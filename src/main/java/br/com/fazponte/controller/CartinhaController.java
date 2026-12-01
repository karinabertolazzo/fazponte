
package br.com.fazponte.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import br.com.fazponte.dto.CartinhaRespostaDTO;
import br.com.fazponte.entity.Cartinha;
import br.com.fazponte.service.CartinhaService;

@RestController
@RequestMapping("/api/cartinhas")
@CrossOrigin(origins = "http://localhost:5173")
public class CartinhaController {

    private final CartinhaService cartinhaService;

    public CartinhaController(CartinhaService cartinhaService) {
        this.cartinhaService = cartinhaService;
    }

    @GetMapping
    public List<CartinhaRespostaDTO> listarTodas() {
        return cartinhaService.listarTodas()
                .stream()
                .map(CartinhaRespostaDTO::new)
                .toList();
    }

    @GetMapping("/campanha/{campanhaId}")
    public List<CartinhaRespostaDTO> listarPorCampanha(
            @PathVariable Long campanhaId) {
        return cartinhaService.listarPorCampanha(campanhaId)
                .stream()
                .map(CartinhaRespostaDTO::new)
                .toList();
    }

    @GetMapping("/{id}")
    public CartinhaRespostaDTO buscarPorId(@PathVariable Long id) {
        return new CartinhaRespostaDTO(cartinhaService.buscarPorId(id));
    }

    @PostMapping("/campanha/{campanhaId}")
    @ResponseStatus(HttpStatus.CREATED)
    public CartinhaRespostaDTO cadastrar(
            @PathVariable Long campanhaId,
            @RequestBody Cartinha cartinha) {
        return new CartinhaRespostaDTO(
                cartinhaService.cadastrar(cartinha, campanhaId));
    }

    @PutMapping("/{id}")
    public CartinhaRespostaDTO atualizar(
            @PathVariable Long id,
            @RequestBody Cartinha dados) {
        return new CartinhaRespostaDTO(
                cartinhaService.atualizar(id, dados));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        cartinhaService.excluir(id);
    }
}
