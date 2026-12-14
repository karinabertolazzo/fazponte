
package br.com.fazponte.controller;

import java.util.Map;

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
    // Devolve a URL segura do Cloudinary para gravar no banco.
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Map<String, String>> enviar(
            @RequestParam("file") MultipartFile arquivo) {

        String urlCloudinary = imagemService.salvar(arquivo);

        return ResponseEntity.ok(Map.of("url", urlCloudinary));
    }
}
