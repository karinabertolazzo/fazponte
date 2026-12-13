package br.com.fazponte.dto;

import java.time.LocalDateTime;

import br.com.fazponte.entity.Cartinha;

// Versão PÚBLICA da cartinha: não traz nenhum dado do padrinho.
public class CartinhaRespostaDTO {

    private Long id;
    private Long campanhaId;
    private String campanhaTitulo;
    private String titulo;
    private String mensagem;
    private String sugestaoPresente;
    private String imagemUrl;
    private String status;
    private Boolean ativo;
    private LocalDateTime dataCadastro;

    public CartinhaRespostaDTO(Cartinha cartinha) {
        this.id = cartinha.getId();
        this.campanhaId = cartinha.getCampanha().getId();
        this.campanhaTitulo = cartinha.getCampanha().getTitulo();
        this.titulo = cartinha.getTitulo();
        this.mensagem = cartinha.getMensagem();
        this.sugestaoPresente = cartinha.getSugestaoPresente();
        this.imagemUrl = cartinha.getImagemUrl();
        this.status = cartinha.getStatus();
        this.ativo = cartinha.getAtivo();
        this.dataCadastro = cartinha.getDataCadastro();
    }

    public Long getId() { return id; }
    public Long getCampanhaId() { return campanhaId; }
    public String getCampanhaTitulo() { return campanhaTitulo; }
    public String getTitulo() { return titulo; }
    public String getMensagem() { return mensagem; }
    public String getSugestaoPresente() { return sugestaoPresente; }
    public String getImagemUrl() { return imagemUrl; }
    public String getStatus() { return status; }
    public Boolean getAtivo() { return ativo; }
    public LocalDateTime getDataCadastro() { return dataCadastro; }
}