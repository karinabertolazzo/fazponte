
package br.com.fazponte.dto;

public class LoginRespostaDTO {

    private String token;
    private String tipoToken;
    private Long usuarioId;
    private String nomeCompleto;
    private String emailAcesso;
    private String tipoUsuario;

    public LoginRespostaDTO() {
    }

    public LoginRespostaDTO(
            String token,
            Long usuarioId,
            String nomeCompleto,
            String emailAcesso,
            String tipoUsuario) {

        this.token = token;
        this.tipoToken = "Bearer";
        this.usuarioId = usuarioId;
        this.nomeCompleto = nomeCompleto;
        this.emailAcesso = emailAcesso;
        this.tipoUsuario = tipoUsuario;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getTipoToken() {
        return tipoToken;
    }

    public void setTipoToken(String tipoToken) {
        this.tipoToken = tipoToken;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getNomeCompleto() {
        return nomeCompleto;
    }

    public void setNomeCompleto(String nomeCompleto) {
        this.nomeCompleto = nomeCompleto;
    }

    public String getEmailAcesso() {
        return emailAcesso;
    }

    public void setEmailAcesso(String emailAcesso) {
        this.emailAcesso = emailAcesso;
    }

    public String getTipoUsuario() {
        return tipoUsuario;
    }

    public void setTipoUsuario(String tipoUsuario) {
        this.tipoUsuario = tipoUsuario;
    }
}
