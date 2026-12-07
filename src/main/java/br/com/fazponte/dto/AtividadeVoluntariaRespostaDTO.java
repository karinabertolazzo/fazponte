
package br.com.fazponte.dto;

import java.time.LocalDateTime;

import br.com.fazponte.entity.AtividadeVoluntaria;

public class AtividadeVoluntariaRespostaDTO {

    private Long id;
    private Long campanhaId;
    private String campanhaTitulo;
    private String titulo;
    private String descricao;
    private String status;
    private Boolean ativo;
    private LocalDateTime dataCadastro;

    public AtividadeVoluntariaRespostaDTO(AtividadeVoluntaria atividade) {

        this.id = atividade.getId();
        this.campanhaId = atividade.getCampanha().getId();
        this.campanhaTitulo = atividade.getCampanha().getTitulo();
        this.titulo = atividade.getTitulo();
        this.descricao = atividade.getDescricao();
        this.status = atividade.getStatus();
        this.ativo = atividade.getAtivo();
        this.dataCadastro = atividade.getDataCadastro();
    }

    public Long getId() {
        return id;
    }

    public Long getCampanhaId() {
        return campanhaId;
    }

    public String getCampanhaTitulo() {
        return campanhaTitulo;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getStatus() {
        return status;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public LocalDateTime getDataCadastro() {
        return dataCadastro;
    }
}
