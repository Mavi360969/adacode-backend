package com.adacode.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "mensagens")
public class Mensagem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "remetente_id")
    private Usuaria remetente;

    @ManyToOne(optional = false)
    @JoinColumn(name = "destinatario_id")
    private Usuaria destinatario;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String texto;

    @Column(name = "enviado_em", insertable = false, updatable = false)
    private LocalDateTime enviadoEm;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Usuaria getRemetente() { return remetente; }
    public void setRemetente(Usuaria remetente) { this.remetente = remetente; }
    public Usuaria getDestinatario() { return destinatario; }
    public void setDestinatario(Usuaria destinatario) { this.destinatario = destinatario; }
    public String getTexto() { return texto; }
    public void setTexto(String texto) { this.texto = texto; }
    public LocalDateTime getEnviadoEm() { return enviadoEm; }
    public void setEnviadoEm(LocalDateTime enviadoEm) { this.enviadoEm = enviadoEm; }
}
