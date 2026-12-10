package br.com.fazponte.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import br.com.fazponte.entity.Campanha;
import br.com.fazponte.entity.Ong;
import br.com.fazponte.enums.TipoLocalCampanha;

public class CampanhaRespostaDTO {

    private Long id;
    private Long ongId;
    private String ongNome;
    private String titulo;
    private String descricao;
    private String tipoCampanha;
    private String tipoParticipacao;
    private String modalidade;
    private LocalDate dataInicio;
    private LocalDate dataFim;
    private String horarioInicio;
    private String horarioFim;
    private String prazoParticipacao;
    private String status;
    private String imagemUrl;
    private Boolean ativo;
    private LocalDateTime dataCadastro;

    // Local já resolvido (o front não precisa saber de onde veio)
    private String tipoLocal;
    private String cidade;
    private String estado;
    private String endereco;
    private String whatsapp;

    // Endereço próprio da campanha, separado em campos (usado na tela de edição).
    // Só vem preenchido quando tipoLocal = OUTRO_ENDERECO.
    private String localCidade;
    private String localEstado;
    private String localBairro;
    private String localRua;
    private String localNumero;
    private String localComplemento;

    public CampanhaRespostaDTO(Campanha campanha) {

        Ong ong = campanha.getOng();

        this.id = campanha.getId();

        this.ongId = ong.getId();
        this.ongNome = ong.getNome();

        this.titulo = campanha.getTitulo();
        this.descricao = campanha.getDescricao();

        this.tipoCampanha = campanha.getTipoCampanha().name();
        this.tipoParticipacao = campanha.getTipoParticipacao().name();
        this.modalidade = campanha.getModalidade() != null
                ? campanha.getModalidade().name()
                : null;

        this.dataInicio = campanha.getDataInicio();
        this.dataFim = campanha.getDataFim();
        this.horarioInicio = campanha.getHorarioInicio() != null
                ? campanha.getHorarioInicio().toString()
                : null;
        this.horarioFim = campanha.getHorarioFim() != null
                ? campanha.getHorarioFim().toString()
                : null;
        // Ex.: "2026-12-10T18:00" (null quando a ONG não definiu prazo)
        this.prazoParticipacao = campanha.getPrazoParticipacao() != null
                ? campanha.getPrazoParticipacao().toString()
                : null;
        this.status = campanha.getStatus().name();

        this.imagemUrl = campanha.getImagemUrl();
        this.ativo = campanha.getAtivo();
        this.dataCadastro = campanha.getDataCadastro();

        // Campanhas antigas sem tipoLocal usam o endereço da sede
        TipoLocalCampanha tipo = campanha.getTipoLocal() != null
                ? campanha.getTipoLocal()
                : TipoLocalCampanha.ENDERECO_SEDE;

        this.tipoLocal = tipo.name();

        switch (tipo) {
            case OUTRO_ENDERECO -> {
                this.localCidade = campanha.getLocalCidade();
                this.localEstado = campanha.getLocalEstado();
                this.localBairro = campanha.getLocalBairro();
                this.localRua = campanha.getLocalRua();
                this.localNumero = campanha.getLocalNumero();
                this.localComplemento = campanha.getLocalComplemento();

                this.cidade = campanha.getLocalCidade();
                this.estado = campanha.getLocalEstado();
                this.endereco = montarEndereco(
                        campanha.getLocalRua(),
                        campanha.getLocalNumero(),
                        campanha.getLocalComplemento(),
                        campanha.getLocalBairro());
            }
            case ENDERECO_SEDE -> {
                this.cidade = ong.getCidade();
                this.estado = ong.getEstado();
                this.endereco = montarEndereco(
                        ong.getRua(),
                        ong.getNumero(),
                        ong.getComplemento(),
                        ong.getBairro());
            }
            case WHATSAPP -> this.whatsapp = ong.getWhatsapp();
        }
    }

    private static String montarEndereco(
            String rua, String numero, String complemento, String bairro) {

        String ruaNumero = Stream.of(rua, numero)
                .filter(p -> p != null && !p.isBlank())
                .collect(Collectors.joining(", "));

        return Stream.of(ruaNumero, complemento, bairro)
                .filter(p -> p != null && !p.isBlank())
                .collect(Collectors.joining(" - "));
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

    public String getModalidade() {
        return modalidade;
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public LocalDate getDataFim() {
        return dataFim;
    }

    public String getHorarioInicio() {
        return horarioInicio;
    }

    public String getHorarioFim() {
        return horarioFim;
    }

    public String getPrazoParticipacao() {
        return prazoParticipacao;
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

    public String getTipoLocal() {
        return tipoLocal;
    }

    public String getCidade() {
        return cidade;
    }

    public String getEstado() {
        return estado;
    }

    public String getEndereco() {
        return endereco;
    }

    public String getWhatsapp() {
        return whatsapp;
    }

    public String getLocalCidade() {
        return localCidade;
    }

    public String getLocalEstado() {
        return localEstado;
    }

    public String getLocalBairro() {
        return localBairro;
    }

    public String getLocalRua() {
        return localRua;
    }

    public String getLocalNumero() {
        return localNumero;
    }

    public String getLocalComplemento() {
        return localComplemento;
    }
}