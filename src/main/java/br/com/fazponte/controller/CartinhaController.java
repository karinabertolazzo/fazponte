package br.com.fazponte.controller;

import java.util.List;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import br.com.fazponte.dto.ApadrinharDTO;
import br.com.fazponte.dto.CartinhaCadastroDTO;
import br.com.fazponte.dto.CartinhaOngRespostaDTO;
import br.com.fazponte.dto.CartinhaPadrinhoRespostaDTO;
import br.com.fazponte.dto.CartinhaRespostaDTO;
import br.com.fazponte.service.CartinhaService;

@RestController
@RequestMapping("/api/cartinhas")
@CrossOrigin(origins = "http://localhost:5173")
public class CartinhaController {

    private final CartinhaService cartinhaService;

    public CartinhaController(CartinhaService cartinhaService) {
        this.cartinhaService = cartinhaService;
    }

    // ---------------- PÚBLICO ----------------

    @GetMapping
    public List<CartinhaRespostaDTO> listarTodas() {
        return cartinhaService.listarTodas()
                .stream().map(CartinhaRespostaDTO::new).toList();
    }

    @GetMapping("/campanha/{campanhaId}")
    public List<CartinhaRespostaDTO> listarPorCampanha(
            @PathVariable Long campanhaId) {
        return cartinhaService.listarPorCampanha(campanhaId)
                .stream().map(CartinhaRespostaDTO::new).toList();
    }

    // ---------------- PADRINHO (logado) ----------------

    @GetMapping("/minhas")
    @SecurityRequirement(name = "bearerAuth")
    public List<CartinhaPadrinhoRespostaDTO> listarMinhas() {
        return cartinhaService.listarMinhas()
                .stream().map(CartinhaPadrinhoRespostaDTO::new).toList();
    }

    @PostMapping("/{id}/apadrinhar")
    @SecurityRequirement(name = "bearerAuth")
    public CartinhaPadrinhoRespostaDTO apadrinhar(
            @PathVariable Long id,
            @RequestBody ApadrinharDTO dados) {
        return new CartinhaPadrinhoRespostaDTO(
                cartinhaService.apadrinhar(id, dados.getTelefone()));
    }

    @PostMapping("/{id}/desistir")
    @SecurityRequirement(name = "bearerAuth")
    public CartinhaRespostaDTO desistir(@PathVariable Long id) {
        return new CartinhaRespostaDTO(cartinhaService.desistir(id));
    }

    // ---------------- ONG (dona da campanha) ----------------

    @GetMapping("/ong/minhas")
    @SecurityRequirement(name = "bearerAuth")
    public List<CartinhaOngRespostaDTO> listarDaMinhaOng() {
        return cartinhaService.listarDaMinhaOng()
                .stream().map(CartinhaOngRespostaDTO::new).toList();
    }

    @PostMapping("/campanha/{campanhaId}")
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityRequirement(name = "bearerAuth")
    public CartinhaOngRespostaDTO cadastrar(
            @PathVariable Long campanhaId,
            @RequestBody CartinhaCadastroDTO dados) {
        return new CartinhaOngRespostaDTO(
                cartinhaService.cadastrarComoOng(campanhaId, dados));
    }

    @PutMapping("/{id}")
    @SecurityRequirement(name = "bearerAuth")
    public CartinhaOngRespostaDTO atualizar(
            @PathVariable Long id,
            @RequestBody CartinhaCadastroDTO dados) {
        return new CartinhaOngRespostaDTO(
                cartinhaService.atualizarComoOng(id, dados));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @SecurityRequirement(name = "bearerAuth")
    public void excluir(@PathVariable Long id) {
        cartinhaService.excluirComoOng(id);
    }

    @PatchMapping("/{id}/cancelar-apadrinhamento")
    @SecurityRequirement(name = "bearerAuth")
    public CartinhaOngRespostaDTO cancelarApadrinhamento(@PathVariable Long id) {
        return new CartinhaOngRespostaDTO(cartinhaService.cancelarApadrinhamento(id));
    }

    @PatchMapping("/{id}/entregue")
    @SecurityRequirement(name = "bearerAuth")
    public CartinhaOngRespostaDTO marcarEntregue(@PathVariable Long id) {
        return new CartinhaOngRespostaDTO(cartinhaService.marcarEntregue(id));
    }
}