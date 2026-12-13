package br.com.fazponte.dto;

import java.time.LocalDateTime;

import br.com.fazponte.entity.Cartinha;

// Versão para a ONG DONA da campanha: inclui nome e telefone do padrinho.
public class CartinhaOngRespostaDTO extends CartinhaRespostaDTO {

    private final String padrinhoNome;
    private final String padrinhoTelefone;
    private final LocalDateTime dataApadrinhamento;

    public CartinhaOngRespostaDTO(Cartinha cartinha) {
        super(cartinha);
        this.padrinhoNome = cartinha.getPadrinhoNome();
        this.padrinhoTelefone = cartinha.getPadrinhoTelefone();
        this.dataApadrinhamento = cartinha.getDataApadrinhamento();
    }

    public String getPadrinhoNome() { return padrinhoNome; }
    public String getPadrinhoTelefone() { return padrinhoTelefone; }
    public LocalDateTime getDataApadrinhamento() { return dataApadrinhamento; }
}