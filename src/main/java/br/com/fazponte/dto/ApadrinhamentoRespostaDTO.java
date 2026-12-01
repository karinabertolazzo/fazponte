
package br.com.fazponte.dto;

import java.time.LocalDateTime;

import br.com.fazponte.entity.Apadrinhamento;

public class ApadrinhamentoRespostaDTO {

    private Long id;
    private Long cartinhaId;
    private String cartinhaTitulo;
    private Long usuarioId;
    private String nomeUsuario;
    private String status;
    private LocalDateTime dataApadrinhamento;
    private LocalDateTime dataEntrega;

    public ApadrinhamentoRespostaDTO(Apadrinhamento apadrinhamento) {

        this.id = apadrinhamento.getId();
        this.cartinhaId = apadrinhamento.getCartinha().getId();
        this.cartinhaTitulo = apadrinhamento.getCartinha().getTitulo();
        this.usuarioId = apadrinhamento.getUsuario().getId();
        this.nomeUsuario = apadrinhamento.getUsuario().getNomeCompleto();
        this.status = apadrinhamento.getStatus();
        this.dataApadrinhamento = apadrinhamento.getDataApadrinhamento();
        this.dataEntrega = apadrinhamento.getDataEntrega();
    }

    public Long getId() {
        return id;
    }

    public Long getCartinhaId() {
        return cartinhaId;
    }

    public String getCartinhaTitulo() {
        return cartinhaTitulo;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public String getNomeUsuario() {
        return nomeUsuario;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getDataApadrinhamento() {
        return dataApadrinhamento;
    }

    public LocalDateTime getDataEntrega() {
        return dataEntrega;
    }
}
