
package br.com.fazponte.security;

import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import br.com.fazponte.entity.Usuario;

@Service
public class JwtService {

    private final SecretKey chaveSecreta;
    private final long tempoExpiracao;

    public JwtService(
            @Value("${fazponte.jwt.secret}") String segredo,
            @Value("${fazponte.jwt.expiration}") long tempoExpiracao) {

        this.chaveSecreta = Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(segredo)
        );

        this.tempoExpiracao = tempoExpiracao;
    }

    public String gerarToken(Usuario usuario) {

        Date agora = new Date();
        Date expiracao = new Date(
                agora.getTime() + tempoExpiracao
        );

        return Jwts.builder()
                .subject(usuario.getId().toString())
                .claim("email", usuario.getEmailAcesso())
                .claim("tipoUsuario", usuario.getTipoUsuario().name())
                .issuedAt(agora)
                .expiration(expiracao)
                .signWith(chaveSecreta)
                .compact();
    }

    public Claims validarToken(String token) {

        return Jwts.parser()
                .verifyWith(chaveSecreta)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public Long extrairUsuarioId(String token) {

        Claims claims = validarToken(token);

        return Long.valueOf(claims.getSubject());
    }

    public boolean tokenValido(String token) {

        try {
            validarToken(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
