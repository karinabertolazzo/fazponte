package br.com.fazponte.dto;

public class CartinhaCadastroDTO {

    private String titulo;
    private String mensagem;
    private String sugestaoPresente;

    public CartinhaCadastroDTO() {
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getMensagem() {
        return mensagem;
    }

    public void setMensagem(String mensagem) {
        this.mensagem = mensagem;
    }

    public String getSugestaoPresente() {
        return sugestaoPresente;
    }

    public void setSugestaoPresente(String sugestaoPresente) {
        this.sugestaoPresente = sugestaoPresente;
    }
}