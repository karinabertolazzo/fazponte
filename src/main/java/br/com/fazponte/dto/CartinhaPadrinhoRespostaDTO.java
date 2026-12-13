package br.com.fazponte.dto;

import java.time.LocalDateTime;

import br.com.fazponte.entity.Cartinha;

// Versão para o PADRINHO: inclui como falar com a ONG para entregar o presente.
public class CartinhaPadrinhoRespostaDTO extends CartinhaRespostaDTO {

    private final String ongNome;
    private final String ongWhatsapp;
    private final String ongCidade;
    private final String ongEstado;
    private final LocalDateTime dataApadrinhamento;

    public CartinhaPadrinhoRespostaDTO(Cartinha cartinha) {
        super(cartinha);
        var ong = cartinha.getCampanha().getOng();
        this.ongNome = ong.getNome();
        this.ongWhatsapp = ong.getWhatsapp();
        this.ongCidade = ong.getCidade();
        this.ongEstado = ong.getEstado();
        this.dataApadrinhamento = cartinha.getDataApadrinhamento();
    }

    public String getOngNome() { return ongNome; }
    public String getOngWhatsapp() { return ongWhatsapp; }
    public String getOngCidade() { return ongCidade; }
    public String getOngEstado() { return ongEstado; }
    public LocalDateTime getDataApadrinhamento() { return dataApadrinhamento; }
}