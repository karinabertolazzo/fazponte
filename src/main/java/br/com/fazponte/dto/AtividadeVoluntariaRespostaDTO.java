
package br.com.fazponte.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import br.com.fazponte.entity.AtividadeVoluntaria;

public class AtividadeVoluntariaRespostaDTO {

    private Long id;
    private Long campanhaId;
    private String campanhaTitulo;
    private String titulo;
    private String descricao;
    private LocalDate dataAtividade;
    private LocalTime horarioInicio;
    private LocalTime horarioFim;
    private Integer quantidadeVagas;
    private String status;
    private Boolean ativo;
    private LocalDateTime dataCadastro;

    public AtividadeVoluntariaRespostaDTO(AtividadeVoluntaria atividade) {
        this.id = atividade.getId();
        this.campanhaId = atividade.getCampanha().getId();
        this.campanhaTitulo = atividade.getCampanha().getTitulo();
        this.titulo = atividade.getTitulo();
        this.descricao = atividade.getDescricao();
        this.dataAtividade = atividade.getDataAtividade();
        this.horarioInicio = atividade.getHorarioInicio();
        this.horarioFim = atividade.getHorarioFim();
        this.quantidadeVagas = atividade.getQuantidadeVagas();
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

    public LocalDate getDataAtividade() {
        return dataAtividade;
    }

    public LocalTime getHorarioInicio() {
        return horarioInicio;
    }

    public LocalTime getHorarioFim() {
        return horarioFim;
    }

    public Integer getQuantidadeVagas() {
        return quantidadeVagas;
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
