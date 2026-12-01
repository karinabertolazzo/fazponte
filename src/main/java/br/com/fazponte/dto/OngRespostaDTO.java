
package br.com.fazponte.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import br.com.fazponte.entity.Ong;

public class OngRespostaDTO {

    private Long id;
    private String nome;
    private String descricao;
    private String cnpj;
    private String emailInstitucional;
    private String whatsapp;

    private String cep;
    private String estado;
    private String cidade;
    private String bairro;
    private String rua;
    private String numero;
    private String complemento;

    private String logoUrl;
    private BigDecimal latitude;
    private BigDecimal longitude;

    private Boolean ativo;
    private LocalDateTime dataCadastro;

    public OngRespostaDTO(Ong ong) {
        this.id = ong.getId();
        this.nome = ong.getNome();
        this.descricao = ong.getDescricao();
        this.cnpj = ong.getCnpj();
        this.emailInstitucional = ong.getEmailInstitucional();
        this.whatsapp = ong.getWhatsapp();

        this.cep = ong.getCep();
        this.estado = ong.getEstado();
        this.cidade = ong.getCidade();
        this.bairro = ong.getBairro();
        this.rua = ong.getRua();
        this.numero = ong.getNumero();
        this.complemento = ong.getComplemento();

        this.logoUrl = ong.getLogoUrl();
        this.latitude = ong.getLatitude();
        this.longitude = ong.getLongitude();

        this.ativo = ong.getAtivo();
        this.dataCadastro = ong.getDataCadastro();
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getCnpj() {
        return cnpj;
    }

    public String getEmailInstitucional() {
        return emailInstitucional;
    }

    public String getWhatsapp() {
        return whatsapp;
    }

    public String getCep() {
        return cep;
    }

    public String getEstado() {
        return estado;
    }

    public String getCidade() {
        return cidade;
    }

    public String getBairro() {
        return bairro;
    }

    public String getRua() {
        return rua;
    }

    public String getNumero() {
        return numero;
    }

    public String getComplemento() {
        return complemento;
    }

    public String getLogoUrl() {
        return logoUrl;
    }

    public BigDecimal getLatitude() {
        return latitude;
    }

    public BigDecimal getLongitude() {
        return longitude;
    }

    public Boolean getAtivo() { 
        return ativo;
    }

    public LocalDateTime getDataCadastro() {
        return dataCadastro;
    }
}
