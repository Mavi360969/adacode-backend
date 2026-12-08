package com.adacode.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "candidaturas", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"usuaria_id", "vaga_externa_id"})
})
public class Candidatura {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuaria_id")
    private Usuaria usuaria;

    @Column(name = "vaga_externa_id", nullable = false)
    private String vagaExternaId;

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false)
    private String empresa;

    @Column(name = "etapa_atual")
    private Integer etapaAtual = 1;

    @Column(name = "data_candidatura", insertable = false, updatable = false)
    private LocalDateTime dataCandidatura;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Usuaria getUsuaria() { return usuaria; }
    public void setUsuaria(Usuaria usuaria) { this.usuaria = usuaria; }
    public String getVagaExternaId() { return vagaExternaId; }
    public void setVagaExternaId(String vagaExternaId) { this.vagaExternaId = vagaExternaId; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getEmpresa() { return empresa; }
    public void setEmpresa(String empresa) { this.empresa = empresa; }
    public Integer getEtapaAtual() { return etapaAtual; }
    public void setEtapaAtual(Integer etapaAtual) { this.etapaAtual = etapaAtual; }
    public LocalDateTime getDataCandidatura() { return dataCandidatura; }
    public void setDataCandidatura(LocalDateTime dataCandidatura) { this.dataCandidatura = dataCandidatura; }
}
