
package br.com.fazponte.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import br.com.fazponte.entity.Doacao;

public class DoacaoRespostaDTO {

    private Long id;
    private Long necessidadeId;
    private String necessidadeNome;
    private Long usuarioId;
    private String nomeUsuario;
    private BigDecimal quantidade;
    private String observacao;
    private String status;
    private LocalDateTime dataCadastro;
    private LocalDateTime dataConfirmacao;

    public DoacaoRespostaDTO(Doacao doacao) {
        this.id = doacao.getId();
        this.necessidadeId = doacao.getNecessidade().getId();
        this.necessidadeNome = doacao.getNecessidade().getNome();
        this.usuarioId = doacao.getUsuario().getId();
        this.nomeUsuario = doacao.getUsuario().getNomeCompleto();
        this.quantidade = doacao.getQuantidade();
        this.observacao = doacao.getObservacao();
        this.status = doacao.getStatus();
        this.dataCadastro = doacao.getDataCadastro();
        this.dataConfirmacao = doacao.getDataConfirmacao();
    }

    public Long getId() {
        return id;
    }

    public Long getNecessidadeId() {
        return necessidadeId;
    }

    public String getNecessidadeNome() {
        return necessidadeNome;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public String getNomeUsuario() {
        return nomeUsuario;
    }

    public BigDecimal getQuantidade() {
        return quantidade;
    }

    public String getObservacao() {
        return observacao;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getDataCadastro() {
        return dataCadastro;
    }

    public LocalDateTime getDataConfirmacao() {
        return dataConfirmacao;
    }
}
