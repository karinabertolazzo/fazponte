package br.com.fazponte.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public class ProgramacaoCampanhaCadastroDTO {

    private LocalDate dataEvento;
    private LocalTime horarioInicio;
    private LocalTime horarioFim;

    public ProgramacaoCampanhaCadastroDTO() {
    }

    public LocalDate getDataEvento() {
        return dataEvento;
    }

    public void setDataEvento(LocalDate dataEvento) {
        this.dataEvento = dataEvento;
    }

    public LocalTime getHorarioInicio() {
        return horarioInicio;
    }

    public void setHorarioInicio(LocalTime horarioInicio) {
        this.horarioInicio = horarioInicio;
    }

    public LocalTime getHorarioFim() {
        return horarioFim;
    }

    public void setHorarioFim(LocalTime horarioFim) {
        this.horarioFim = horarioFim;
    }
}