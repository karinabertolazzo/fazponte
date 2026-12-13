package br.com.fazponte.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "cartinha")
public class Cartinha {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campanha_id", nullable = false)
    private Campanha campanha;

    @Column(nullable = false, length = 150)
    private String titulo;

    // Opcional: a cartinha pode ser apenas a imagem.
    @Column(columnDefinition = "TEXT")
    private String mensagem;

    @Column(name = "sugestao_presente", columnDefinition = "TEXT")
    private String sugestaoPresente;

    @Column(name = "imagem_url", length = 500)
    private String imagemUrl;

    // DISPONIVEL -> APADRINHADA -> ENTREGUE
    @Column(nullable = false, length = 30)
    private String status = "DISPONIVEL";

    // Quem apadrinhou (preenchido só enquanto APADRINHADA/ENTREGUE).
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "padrinho_id")
    private Usuario padrinho;

    @Column(name = "padrinho_nome", length = 150)
    private String padrinhoNome;

    @Column(name = "padrinho_telefone", length = 20)
    private String padrinhoTelefone;

    @Column(name = "data_apadrinhamento")
    private LocalDateTime dataApadrinhamento;

    @Column(nullable = false)
    private Boolean ativo = true;

    @Column(name = "data_cadastro", nullable = false, updatable = false)
    private LocalDateTime dataCadastro;

    @PrePersist
    public void prePersist() {
        dataCadastro = LocalDateTime.now();
    }

    public Cartinha() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Campanha getCampanha() { return campanha; }
    public void setCampanha(Campanha campanha) { this.campanha = campanha; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getMensagem() { return mensagem; }
    public void setMensagem(String mensagem) { this.mensagem = mensagem; }

    public String getSugestaoPresente() { return sugestaoPresente; }
    public void setSugestaoPresente(String sugestaoPresente) { this.sugestaoPresente = sugestaoPresente; }

    public String getImagemUrl() { return imagemUrl; }
    public void setImagemUrl(String imagemUrl) { this.imagemUrl = imagemUrl; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Usuario getPadrinho() { return padrinho; }
    public void setPadrinho(Usuario padrinho) { this.padrinho = padrinho; }

    public String getPadrinhoNome() { return padrinhoNome; }
    public void setPadrinhoNome(String padrinhoNome) { this.padrinhoNome = padrinhoNome; }

    public String getPadrinhoTelefone() { return padrinhoTelefone; }
    public void setPadrinhoTelefone(String padrinhoTelefone) { this.padrinhoTelefone = padrinhoTelefone; }

    public LocalDateTime getDataApadrinhamento() { return dataApadrinhamento; }
    public void setDataApadrinhamento(LocalDateTime dataApadrinhamento) { this.dataApadrinhamento = dataApadrinhamento; }

    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }

    public LocalDateTime getDataCadastro() { return dataCadastro; }
}