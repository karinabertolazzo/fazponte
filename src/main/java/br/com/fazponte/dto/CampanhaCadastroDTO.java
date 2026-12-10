package br.com.fazponte.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import br.com.fazponte.enums.TipoCampanha;
import br.com.fazponte.enums.TipoParticipacao;
import br.com.fazponte.enums.ModalidadeCampanha;
import br.com.fazponte.enums.TipoLocalCampanha;

public class CampanhaCadastroDTO {

    private String titulo;
    private String descricao;

    private TipoCampanha tipoCampanha;
    private TipoParticipacao tipoParticipacao;
    private ModalidadeCampanha modalidade;

    private LocalDate dataInicio;
    private LocalDate dataFim;
    private LocalTime horarioInicio;
    private LocalTime horarioFim;
    private LocalDateTime prazoParticipacao;

    private TipoLocalCampanha tipoLocal;

    private String localCidade;
    private String localEstado;
    private String localBairro;
    private String localRua;
    private String localNumero;
    private String localComplemento;

    private String imagemUrl;

    private List<AtividadeVoluntariaCadastroDTO> atividadesVoluntarias;
    private List<ProgramacaoCampanhaCadastroDTO> programacoes;
    private List<CartinhaCadastroDTO> cartinhas;

    public CampanhaCadastroDTO() {
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public TipoCampanha getTipoCampanha() {
        return tipoCampanha;
    }

    public void setTipoCampanha(TipoCampanha tipoCampanha) {
        this.tipoCampanha = tipoCampanha;
    }

    public TipoParticipacao getTipoParticipacao() {
        return tipoParticipacao;
    }

    public void setTipoParticipacao(TipoParticipacao tipoParticipacao) {
        this.tipoParticipacao = tipoParticipacao;
    }

    public ModalidadeCampanha getModalidade() {
        return modalidade;
    }

    public void setModalidade(ModalidadeCampanha modalidade) {
        this.modalidade = modalidade;
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public void setDataInicio(LocalDate dataInicio) {
        this.dataInicio = dataInicio;
    }

    public LocalDate getDataFim() {
        return dataFim;
    }

    public void setDataFim(LocalDate dataFim) {
        this.dataFim = dataFim;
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

    public LocalDateTime getPrazoParticipacao() {
        return prazoParticipacao;
    }

    public void setPrazoParticipacao(LocalDateTime prazoParticipacao) {
        this.prazoParticipacao = prazoParticipacao;
    }

    public TipoLocalCampanha getTipoLocal() {
        return tipoLocal;
    }

    public void setTipoLocal(TipoLocalCampanha tipoLocal) {
        this.tipoLocal = tipoLocal;
    }

    public String getLocalCidade() {
        return localCidade;
    }

    public void setLocalCidade(String localCidade) {
        this.localCidade = localCidade;
    }

    public String getLocalEstado() {
        return localEstado;
    }

    public void setLocalEstado(String localEstado) {
        this.localEstado = localEstado;
    }

    public String getLocalBairro() {
        return localBairro;
    }

    public void setLocalBairro(String localBairro) {
        this.localBairro = localBairro;
    }

    public String getLocalRua() {
        return localRua;
    }

    public void setLocalRua(String localRua) {
        this.localRua = localRua;
    }

    public String getLocalNumero() {
        return localNumero;
    }

    public void setLocalNumero(String localNumero) {
        this.localNumero = localNumero;
    }

    public String getLocalComplemento() {
        return localComplemento;
    }

    public void setLocalComplemento(String localComplemento) {
        this.localComplemento = localComplemento;
    }

    public String getImagemUrl() {
        return imagemUrl;
    }

    public void setImagemUrl(String imagemUrl) {
        this.imagemUrl = imagemUrl;
    }

    public List<AtividadeVoluntariaCadastroDTO> getAtividadesVoluntarias() {
        return atividadesVoluntarias;
    }

    public void setAtividadesVoluntarias(
            List<AtividadeVoluntariaCadastroDTO> atividadesVoluntarias) {
        this.atividadesVoluntarias = atividadesVoluntarias;
    }

    public List<ProgramacaoCampanhaCadastroDTO> getProgramacoes() {
        return programacoes;
    }

    public void setProgramacoes(
            List<ProgramacaoCampanhaCadastroDTO> programacoes) {
        this.programacoes = programacoes;
    }

    public List<CartinhaCadastroDTO> getCartinhas() {
        return cartinhas;
    }

    public void setCartinhas(List<CartinhaCadastroDTO> cartinhas) {
        this.cartinhas = cartinhas;
    }
}