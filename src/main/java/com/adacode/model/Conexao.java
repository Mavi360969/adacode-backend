package com.adacode.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "conexoes", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"solicitante_id", "destinatario_id"})
})
public class Conexao {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "solicitante_id")
    private Usuaria solicitante;

    @ManyToOne(optional = false)
    @JoinColumn(name = "destinatario_id")
    private Usuaria destinatario;

    @Column(nullable = false)
    private String status = "PENDENTE";

    @Column(name = "criado_em", insertable = false, updatable = false)
    private LocalDateTime criadoEm;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Usuaria getSolicitante() { return solicitante; }
    public void setSolicitante(Usuaria solicitante) { this.solicitante = solicitante; }
    public Usuaria getDestinatario() { return destinatario; }
    public void setDestinatario(Usuaria destinatario) { this.destinatario = destinatario; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
}
