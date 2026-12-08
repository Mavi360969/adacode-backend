package com.adacode.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "workshops")
public class Workshop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false)
    private String palestrante;

    @Column(name = "cargo_palestrante")
    private String cargoPalestrante;

    @Column(name = "data_inicio", nullable = false)
    private LocalDateTime dataInicio;

    @Column(name = "duracao_minutos")
    private Integer duracaoMinutos = 90;

    @Column(nullable = false)
    private String formato;

    private String localizacao;

    @Column(name = "vagas_totais")
    private Integer vagasTotais = 30;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String descricao;

    // --- GETTERS E SETTERS ---

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getPalestrante() { return palestrante; }
    public void setPalestrante(String palestrante) { this.palestrante = palestrante; }

    public String getCargoPalestrante() { return cargoPalestrante; }
    public void setCargoPalestrante(String cargoPalestrante) { this.cargoPalestrante = cargoPalestrante; }

    public LocalDateTime getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDateTime dataInicio) { this.dataInicio = dataInicio; }

    public Integer getDuracaoMinutos() { return duracaoMinutos; }
    public void setDuracaoMinutos(Integer duracaoMinutos) { this.duracaoMinutos = duracaoMinutos; }

    public String getFormato() { return formato; }
    public void setFormato(String formato) { this.formato = formato; }

    public String getLocalizacao() { return localizacao; }
    public void setLocalizacao(String localizacao) { this.localizacao = localizacao; }

    public Integer getVagasTotais() { return vagasTotais; }
    public void setVagasTotais(Integer vagasTotais) { this.vagasTotais = vagasTotais; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
}