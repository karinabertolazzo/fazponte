
package br.com.fazponte.dto;

import br.com.fazponte.entity.TipoUsuario;
import br.com.fazponte.entity.Usuario;

public class UsuarioRespostaDTO {

    private Long id;
    private String nomeCompleto;
    private String emailAcesso;
    private TipoUsuario tipoUsuario;
    private Long ongId;

    public UsuarioRespostaDTO(Usuario usuario) {
        this.id = usuario.getId();
        this.nomeCompleto = usuario.getNomeCompleto();
        this.emailAcesso = usuario.getEmailAcesso();
        this.tipoUsuario = usuario.getTipoUsuario();

        if (usuario.getOng() != null) {
            this.ongId = usuario.getOng().getId();
        }
    }

    public Long getId() {
        return id;
    }

    public String getNomeCompleto() {
        return nomeCompleto;
    }

    public String getEmailAcesso() {
        return emailAcesso;
    }

    public TipoUsuario getTipoUsuario() {
        return tipoUsuario;
    }

    public Long getOngId() {
        return ongId;
    }
}
