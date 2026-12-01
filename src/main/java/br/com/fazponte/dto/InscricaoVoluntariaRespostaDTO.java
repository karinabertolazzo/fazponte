
package br.com.fazponte.dto;

import java.time.LocalDateTime;

import br.com.fazponte.entity.InscricaoVoluntaria;

public class InscricaoVoluntariaRespostaDTO {

    private Long id;
    private Long atividadeId;
    private String atividadeTitulo;
    private Long usuarioId;
    private String nomeUsuario;
    private String status;
    private LocalDateTime dataInscricao;
    private LocalDateTime dataResposta;

    public InscricaoVoluntariaRespostaDTO(InscricaoVoluntaria inscricao) {
        this.id = inscricao.getId();
        this.atividadeId = inscricao.getAtividadeVoluntaria().getId();
        this.atividadeTitulo = inscricao.getAtividadeVoluntaria().getTitulo();
        this.usuarioId = inscricao.getUsuario().getId();
        this.nomeUsuario = inscricao.getUsuario().getNomeCompleto();
        this.status = inscricao.getStatus();
        this.dataInscricao = inscricao.getDataInscricao();
        this.dataResposta = inscricao.getDataResposta();
    }

    public Long getId() {
        return id;
    }

    public Long getAtividadeId() {
        return atividadeId;
    }

    public String getAtividadeTitulo() {
        return atividadeTitulo;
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

    public LocalDateTime getDataInscricao() {
        return dataInscricao;
    }

    public LocalDateTime getDataResposta() {
        return dataResposta;
    }
}
