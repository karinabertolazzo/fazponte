
package br.com.fazponte.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import br.com.fazponte.dto.LoginDTO;
import br.com.fazponte.dto.LoginRespostaDTO;
import br.com.fazponte.service.AuthService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginRespostaDTO> login(
            @Valid @RequestBody LoginDTO dados) {

        LoginRespostaDTO resposta = authService.login(dados);

        return ResponseEntity.ok(resposta);
    }
}
