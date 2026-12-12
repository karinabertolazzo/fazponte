package br.com.fazponte.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import br.com.fazponte.entity.Usuario;
import br.com.fazponte.enums.TipoUsuario;

// Guarda as imagens enviadas pelas ONGs numa pasta do servidor
// e serve esses arquivos de volta para o site.
@Service
public class ImagemService {

    private static final long TAMANHO_MAXIMO = 5L * 1024 * 1024; // 5 MB

    // Nomes gerados pelo próprio sistema: UUID + extensão permitida.
    private static final Pattern NOME_VALIDO = Pattern.compile(
            "^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.(jpg|png|webp)$"
    );

    private final Path pasta;

    public ImagemService(
            @Value("${fazponte.upload.dir:uploads}") String diretorio) {

        this.pasta = Path.of(diretorio).toAbsolutePath().normalize();

        try {
            Files.createDirectories(this.pasta);
        } catch (IOException e) {
            throw new IllegalStateException(
                    "Não foi possível criar a pasta de uploads: " + this.pasta, e);
        }
    }

    // ENVIO

    public String salvar(MultipartFile arquivo) {

        exigirResponsavelDeOng();

        if (arquivo == null || arquivo.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Selecione uma imagem para enviar."
            );
        }

        if (arquivo.getSize() > TAMANHO_MAXIMO) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "A imagem deve ter no máximo 5 MB."
            );
        }

        // O tipo é descoberto pelo conteúdo do arquivo, não pelo nome
        // nem pelo Content-Type que o navegador informa.
        String extensao = detectarExtensao(arquivo);

        if (extensao == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Envie uma imagem JPG, PNG ou WebP."
            );
        }

        String nome = UUID.randomUUID() + "." + extensao;
        Path destino = pasta.resolve(nome).normalize();

        try (InputStream entrada = arquivo.getInputStream()) {
            Files.copy(entrada, destino);
        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Não foi possível salvar a imagem."
            );
        }

        return nome;
    }

    // LEITURA

    public Resource carregar(String nome) {

        if (nome == null || !NOME_VALIDO.matcher(nome).matches()) {
            throw naoEncontrada();
        }

        Path arquivo = pasta.resolve(nome).normalize();

        if (!arquivo.startsWith(pasta) || !Files.isRegularFile(arquivo)) {
            throw naoEncontrada();
        }

        return new FileSystemResource(arquivo);
    }

    public MediaType tipoDe(String nome) {

        if (nome.endsWith(".png")) {
            return MediaType.IMAGE_PNG;
        }

        if (nome.endsWith(".webp")) {
            return MediaType.parseMediaType("image/webp");
        }

        return MediaType.IMAGE_JPEG;
    }

    // APOIO

    private ResponseStatusException naoEncontrada() {
        return new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Imagem não encontrada."
        );
    }

    private void exigirResponsavelDeOng() {

        var autenticacao = SecurityContextHolder
                .getContext()
                .getAuthentication();

        if (autenticacao == null ||
                !(autenticacao.getPrincipal() instanceof Usuario usuario)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Usuário não autenticado."
            );
        }

        if (usuario.getTipoUsuario() != TipoUsuario.RESPONSAVEL_ONG) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Apenas responsáveis de ONG podem enviar imagens."
            );
        }
    }

    // Olha os primeiros bytes do arquivo (assinatura) para saber o formato.
    private String detectarExtensao(MultipartFile arquivo) {

        byte[] c = new byte[12];
        int lidos;

        try (InputStream entrada = arquivo.getInputStream()) {
            lidos = entrada.readNBytes(c, 0, c.length);
        } catch (IOException e) {
            return null;
        }

        // JPEG: FF D8 FF
        if (lidos >= 3
                && c[0] == (byte) 0xFF
                && c[1] == (byte) 0xD8
                && c[2] == (byte) 0xFF) {
            return "jpg";
        }

        // PNG: 89 50 4E 47 0D 0A 1A 0A
        if (lidos >= 8
                && c[0] == (byte) 0x89 && c[1] == 'P' && c[2] == 'N'
                && c[3] == 'G' && c[4] == 0x0D && c[5] == 0x0A
                && c[6] == 0x1A && c[7] == 0x0A) {
            return "png";
        }

        // WebP: "RIFF" .... "WEBP"
        if (lidos >= 12
                && c[0] == 'R' && c[1] == 'I' && c[2] == 'F' && c[3] == 'F'
                && c[8] == 'W' && c[9] == 'E' && c[10] == 'B' && c[11] == 'P') {
            return "webp";
        }

        return null;
    }
}