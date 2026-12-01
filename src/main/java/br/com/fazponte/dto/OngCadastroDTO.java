
package br.com.fazponte.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class OngCadastroDTO {

    // Dados institucionais

    @NotBlank(message = "O nome da ONG é obrigatório.")
    @Size(max = 150)
    private String nome;

    @NotBlank(message = "A descrição é obrigatória.")
    private String descricao;

    @Size(max = 18)
    private String cnpj;

    @NotBlank(message = "O e-mail institucional é obrigatório.")
    @Email(message = "Informe um e-mail institucional válido.")
    @Size(max = 150)
    private String emailInstitucional;

    @NotBlank(message = "O WhatsApp é obrigatório.")
    @Size(max = 20)
    private String whatsapp;

    @NotBlank(message = "O CEP é obrigatório.")
    @Size(max = 9)
    private String cep;

    @NotBlank(message = "O estado é obrigatório.")
    @Size(min = 2, max = 2)
    private String estado;

    @NotBlank(message = "A cidade é obrigatória.")
    @Size(max = 100)
    private String cidade;

    @NotBlank(message = "O bairro é obrigatório.")
    @Size(max = 100)
    private String bairro;

    @NotBlank(message = "A rua é obrigatória.")
    @Size(max = 150)
    private String rua;

    @NotBlank(message = "O número é obrigatório.")
    @Size(max = 20)
    private String numero;

    @Size(max = 100)
    private String complemento;

    @Size(max = 500)
    private String logoUrl;

    // Dados da pessoa responsável

    @NotBlank(message = "O nome do responsável é obrigatório.")
    @Size(max = 150)
    private String nomeResponsavel;

    @NotBlank(message = "O e-mail de acesso é obrigatório.")
    @Email(message = "Informe um e-mail de acesso válido.")
    @Size(max = 150)
    private String emailAcesso;

    @NotBlank(message = "A senha é obrigatória.")
    @Size(min = 8, message = "A senha deve ter pelo menos 8 caracteres.")
    private String senha;

    @NotBlank(message = "A confirmação da senha é obrigatória.")
    private String confirmarSenha;

    public OngCadastroDTO() {
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getCnpj() {
        return cnpj;
    }

    public void setCnpj(String cnpj) {
        this.cnpj = cnpj;
    }

    public String getEmailInstitucional() {
        return emailInstitucional;
    }

    public void setEmailInstitucional(String emailInstitucional) {
        this.emailInstitucional = emailInstitucional;
    }

    public String getWhatsapp() {
        return whatsapp;
    }

    public void setWhatsapp(String whatsapp) {
        this.whatsapp = whatsapp;
    }

    public String getCep() {
        return cep;
    }

    public void setCep(String cep) {
        this.cep = cep;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public String getBairro() {
        return bairro;
    }

    public void setBairro(String bairro) {
        this.bairro = bairro;
    }

    public String getRua() {
        return rua;
    }

    public void setRua(String rua) {
        this.rua = rua;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getComplemento() {
        return complemento;
    }

    public void setComplemento(String complemento) {
        this.complemento = complemento;
    }

    public String getLogoUrl() {
        return logoUrl;
    }

    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
    }

    public String getNomeResponsavel() {
        return nomeResponsavel;
    }

    public void setNomeResponsavel(String nomeResponsavel) {
        this.nomeResponsavel = nomeResponsavel;
    }

    public String getEmailAcesso() {
        return emailAcesso;
    }

    public void setEmailAcesso(String emailAcesso) {
        this.emailAcesso = emailAcesso;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public String getConfirmarSenha() {
        return confirmarSenha;
    }

    public void setConfirmarSenha(String confirmarSenha) {
        this.confirmarSenha = confirmarSenha;
    }
}
