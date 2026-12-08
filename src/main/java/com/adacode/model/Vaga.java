package com.adacode.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "vagas")
public class Vaga {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false)
    private String empresa;

    @Column(nullable = false)
    private String localizacao;

    @Column(name = "modelo_trabalho", nullable = false)
    private String modeloTrabalho;

    @Column(nullable = false)
    private String senioridade;

    @Column(nullable = false)
    private String area;

    @Column(name = "faixa_salarial")
    private String faixaSalarial;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String descricao;

    @Column(name = "publicado_em", insertable = false, updatable = false)
    private LocalDateTime publicadoEm;

    // --- GETTERS E SETTERS ---

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getEmpresa() { return empresa; }
    public void setEmpresa(String empresa) { this.empresa = empresa; }

    public String getLocalizacao() { return localizacao; }
    public void setLocalizacao(String localizacao) { this.localizacao = localizacao; }

    public String getModeloTrabalho() { return modeloTrabalho; }
    public void setModeloTrabalho(String modeloTrabalho) { this.modeloTrabalho = modeloTrabalho; }

    public String getSenioridade() { return senioridade; }
    public void setSenioridade(String senioridade) { this.senioridade = senioridade; }

    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }

    public String getFaixaSalarial() { return faixaSalarial; }
    public void setFaixaSalarial(String faixaSalarial) { this.faixaSalarial = faixaSalarial; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public LocalDateTime getPublicadoEm() { return publicadoEm; }
    public void setPublicadoEm(LocalDateTime publicadoEm) { this.publicadoEm = publicadoEm; }
}