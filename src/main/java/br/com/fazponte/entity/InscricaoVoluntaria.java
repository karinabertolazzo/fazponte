
package br.com.fazponte.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "inscricao_voluntaria")
public class InscricaoVoluntaria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "atividade_voluntaria_id", nullable = false)
    private AtividadeVoluntaria atividadeVoluntaria;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false, length = 30)
    private String status = "PENDENTE";

    private LocalDateTime dataInscricao;

    private LocalDateTime dataResposta;

    @PrePersist
    public void prePersist() {
        if (dataInscricao == null) {
            dataInscricao = LocalDateTime.now();
        }
    }

    public InscricaoVoluntaria() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public AtividadeVoluntaria getAtividadeVoluntaria() {
        return atividadeVoluntaria;
    }

    public void setAtividadeVoluntaria(AtividadeVoluntaria atividadeVoluntaria) {
        this.atividadeVoluntaria = atividadeVoluntaria;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getDataInscricao() {
        return dataInscricao;
    }

    public void setDataInscricao(LocalDateTime dataInscricao) {
        this.dataInscricao = dataInscricao;
    }

    public LocalDateTime getDataResposta() {
        return dataResposta;
    }

    public void setDataResposta(LocalDateTime dataResposta) {
        this.dataResposta = dataResposta;
    }
}
