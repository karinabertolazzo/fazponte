package br.com.fazponte.controller;

import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import br.com.fazponte.service.ImagemService;

@RestController
@RequestMapping("/api/imagens")
@CrossOrigin(origins = "http://localhost:5173")
public class ImagemController {

    private final ImagemService imagemService;

    public ImagemController(ImagemService imagemService) {
        this.imagemService = imagemService;
    }

    // ENVIO DE IMAGEM (só responsável de ONG logado)
    // Devolve o endereço que deve ser gravado em "imagemUrl" da campanha.
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Map<String, String>> enviar(
            @RequestParam("file") MultipartFile arquivo) {

        String nome = imagemService.salvar(arquivo);

        return ResponseEntity.ok(Map.of("url", "/api/imagens/" + nome));
    }

    // CONSULTA PÚBLICA DA IMAGEM
    @GetMapping("/{nome:.+}")
    public ResponseEntity<Resource> buscar(@PathVariable String nome) {

        Resource imagem = imagemService.carregar(nome);

        return ResponseEntity.ok()
                .contentType(imagemService.tipoDe(nome))
                .header("X-Content-Type-Options", "nosniff")
                .cacheControl(CacheControl.maxAge(30, TimeUnit.DAYS).cachePublic())
                .body(imagem);
    }
}