package br.com.fazponte.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import br.com.fazponte.enums.StatusCampanha;
import br.com.fazponte.enums.TipoCampanha;
import br.com.fazponte.enums.TipoParticipacao;
import br.com.fazponte.enums.ModalidadeCampanha;
import br.com.fazponte.enums.TipoLocalCampanha;

import jakarta.persistence.*;

@Entity
@Table(name = "campanha")
public class Campanha {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ong_id", nullable = false)
    private Ong ong;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_campanha", nullable = false, length = 50)
    private TipoCampanha tipoCampanha;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_participacao", nullable = false, length = 20)
    private TipoParticipacao tipoParticipacao;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private ModalidadeCampanha modalidade;

    @Column(name = "prazo_participacao")
    private LocalDateTime prazoParticipacao;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_local", length = 30)
    private TipoLocalCampanha tipoLocal;

    @Column(name = "local_cidade", length = 100)
    private String localCidade;

    @Column(name = "local_estado", length = 2)
    private String localEstado;

    @Column(name = "local_bairro", length = 100)
    private String localBairro;

    @Column(name = "local_rua", length = 150)
    private String localRua;

    @Column(name = "local_numero", length = 20)
    private String localNumero;

    @Column(name = "local_complemento", length = 100)
    private String localComplemento;

    // Nulo em campanhas contínuas (a V13 já liberou nulo no banco)
    @Column(name = "data_inicio")
    private LocalDate dataInicio;

    @Column(name = "data_fim")
    private LocalDate dataFim;

    // Só eventos têm horário; nulo em campanhas contínuas
    @Column(name = "horario_inicio")
    private LocalTime horarioInicio;

    @Column(name = "horario_fim")
    private LocalTime horarioFim;

    // Toda campanha nasce ativa
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusCampanha status = StatusCampanha.ATIVA;

    @Column(name = "imagem_url", length = 500)
    private String imagemUrl;

    @Column(nullable = false)
    private Boolean ativo = true;

    @Column(name = "data_cadastro", updatable = false)
    private LocalDateTime dataCadastro;

    @PrePersist
    public void prePersist() {
        dataCadastro = LocalDateTime.now();
    }

    public Campanha() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Ong getOng() {
        return ong;
    }

    public void setOng(Ong ong) {
        this.ong = ong;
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

    public StatusCampanha getStatus() {
        return status;
    }

    public void setStatus(StatusCampanha status) {
        this.status = status;
    }

    public String getImagemUrl() {
        return imagemUrl;
    }

    public void setImagemUrl(String imagemUrl) {
        this.imagemUrl = imagemUrl;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }

    public LocalDateTime getDataCadastro() {
        return dataCadastro;
    }

    public void setDataCadastro(LocalDateTime dataCadastro) {
        this.dataCadastro = dataCadastro;
    }
}