package br.com.fazponte.service;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

import br.com.fazponte.entity.Usuario;
import br.com.fazponte.enums.TipoUsuario;

// Envia as imagens (ONGs e usuários) para o Cloudinary e retorna a URL pública segura.
@Service
public class ImagemService {

    private static final long TAMANHO_MAXIMO = 5L * 1024 * 1024; // 5 MB

    private final Cloudinary cloudinary;

    public ImagemService(
            @Value("${CLOUDINARY_CLOUD_NAME:}") String cloudName,
            @Value("${CLOUDINARY_API_KEY:}") String apiKey,
            @Value("${CLOUDINARY_API_SECRET:}") String apiSecret) {

        this.cloudinary = new Cloudinary(ObjectUtils.asMap(
                "cloud_name", cloudName,
                "api_key", apiKey,
                "api_secret", apiSecret,
                "secure", true
        ));
    }

    // ENVIO

    public String salvar(MultipartFile arquivo) {

        // Qualquer usuário logado pode enviar imagem (foto de perfil ou imagens da ONG).
        Usuario usuario = exigirUsuarioLogado();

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

        String pasta = usuario.getTipoUsuario() == TipoUsuario.RESPONSAVEL_ONG
                ? "fazponte/ongs/"
                : "fazponte/usuarios/";

        String publicId = pasta + UUID.randomUUID();

        try {
            Map<?, ?> resultado = cloudinary.uploader().upload(
                    arquivo.getBytes(),
                    ObjectUtils.asMap(
                            "public_id", publicId,
                            "resource_type", "image"
                    )
            );

            Object urlSegura = resultado.get("secure_url");

            if (urlSegura == null) {
                throw new ResponseStatusException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "Cloudinary não retornou a URL da imagem."
                );
            }

            return urlSegura.toString();

        } catch (ResponseStatusException e) {
            throw e;
        } catch (IOException e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Não foi possível ler a imagem."
            );
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Falha ao enviar a imagem para o Cloudinary."
            );
        }
    }

    // APOIO

    private Usuario exigirUsuarioLogado() {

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

        return usuario;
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