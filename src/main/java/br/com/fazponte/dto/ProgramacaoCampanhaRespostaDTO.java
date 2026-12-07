
package br.com.fazponte.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import br.com.fazponte.entity.ProgramacaoCampanha;

public class ProgramacaoCampanhaRespostaDTO {

    private Long id;
    private Long campanhaId;
    private LocalDate dataEvento;
    private LocalTime horarioInicio;
    private LocalTime horarioFim;
    private Boolean ativo;
    private LocalDateTime dataCadastro;

    public ProgramacaoCampanhaRespostaDTO(ProgramacaoCampanha programacao) {

        this.id = programacao.getId();
        this.campanhaId = programacao.getCampanha().getId();
        this.dataEvento = programacao.getDataEvento();
        this.horarioInicio = programacao.getHorarioInicio();
        this.horarioFim = programacao.getHorarioFim();
        this.ativo = programacao.getAtivo();
        this.dataCadastro = programacao.getDataCadastro();
    }

    public Long getId() {
        return id;
    }

    public Long getCampanhaId() {
        return campanhaId;
    }

    public LocalDate getDataEvento() {
        return dataEvento;
    }

    public LocalTime getHorarioInicio() {
        return horarioInicio;
    }

    public LocalTime getHorarioFim() {
        return horarioFim;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public LocalDateTime getDataCadastro() {
        return dataCadastro;
    }
}
