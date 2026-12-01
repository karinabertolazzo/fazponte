
package br.com.fazponte.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import br.com.fazponte.entity.Campanha;

public class CampanhaRespostaDTO {

    private Long id;
    private Long ongId;
    private String ongNome;
    private String titulo;
    private String descricao;
    private String tipoCampanha;
    private String tipoParticipacao;
    private LocalDate dataInicio;
    private LocalDate dataFim;
    private String status;
    private String imagemUrl;
    private Boolean ativo;
    private LocalDateTime dataCadastro;

    public CampanhaRespostaDTO(Campanha campanha) {

        this.id = campanha.getId();

        this.ongId = campanha.getOng().getId();
        this.ongNome = campanha.getOng().getNome();

        this.titulo = campanha.getTitulo();
        this.descricao = campanha.getDescricao();

        this.tipoCampanha = campanha.getTipoCampanha().name();
        this.tipoParticipacao = campanha.getTipoParticipacao().name();

        this.dataInicio = campanha.getDataInicio();
        this.dataFim = campanha.getDataFim();
        this.status = campanha.getStatus().name();

        this.imagemUrl = campanha.getImagemUrl();
        this.ativo = campanha.getAtivo();
        this.dataCadastro = campanha.getDataCadastro();
    }

    public Long getId() {
        return id;
    }

    public Long getOngId() {
        return ongId;
    }

    public String getOngNome() {
        return ongNome;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getTipoCampanha() {
        return tipoCampanha;
    }

    public String getTipoParticipacao() {
        return tipoParticipacao;
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public LocalDate getDataFim() {
        return dataFim;
    }

    public String getStatus() {
        return status;
    }

    public String getImagemUrl() {
        return imagemUrl;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public LocalDateTime getDataCadastro() {
        return dataCadastro;
    }
}
