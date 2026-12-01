
package br.com.fazponte.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import br.com.fazponte.entity.Necessidade;

public class NecessidadeRespostaDTO {

    private Long id;
    private Long campanhaId;
    private String campanhaTitulo;
    private String nome;
    private String descricao;
    private BigDecimal quantidadeNecessaria;
    private String unidadeMedida;
    private Boolean ativo;
    private LocalDateTime dataCadastro;

    public NecessidadeRespostaDTO(Necessidade necessidade) {

        this.id = necessidade.getId();

        this.campanhaId = necessidade.getCampanha().getId();
        this.campanhaTitulo = necessidade.getCampanha().getTitulo();

        this.nome = necessidade.getNome();
        this.descricao = necessidade.getDescricao();
        this.quantidadeNecessaria = necessidade.getQuantidadeNecessaria();
        this.unidadeMedida = necessidade.getUnidadeMedida();
        this.ativo = necessidade.getAtivo();
        this.dataCadastro = necessidade.getDataCadastro();
    }

    public Long getId() {
        return id;
    }

    public Long getCampanhaId() {
        return campanhaId;
    }

    public String getCampanhaTitulo() {
        return campanhaTitulo;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public BigDecimal getQuantidadeNecessaria() {
        return quantidadeNecessaria;
    }

    public String getUnidadeMedida() {
        return unidadeMedida;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public LocalDateTime getDataCadastro() {
        return dataCadastro;
    }
}
