
package br.com.fazponte.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "apadrinhamento")
public class Apadrinhamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cartinha_id", nullable = false)
    private Cartinha cartinha;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false, length = 30)
    private String status = "APADRINHADA";

    private LocalDateTime dataApadrinhamento;

    private LocalDateTime dataEntrega;

    @PrePersist
    public void prePersist() {
        if (dataApadrinhamento == null) {
            dataApadrinhamento = LocalDateTime.now();
        }
    }

    public Apadrinhamento() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Cartinha getCartinha() {
        return cartinha;
    }

    public void setCartinha(Cartinha cartinha) {
        this.cartinha = cartinha;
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

    public LocalDateTime getDataApadrinhamento() {
        return dataApadrinhamento;
    }

    public void setDataApadrinhamento(LocalDateTime dataApadrinhamento) {
        this.dataApadrinhamento = dataApadrinhamento;
    }

    public LocalDateTime getDataEntrega() {
        return dataEntrega;
    }

    public void setDataEntrega(LocalDateTime dataEntrega) {
        this.dataEntrega = dataEntrega;
    }
}
