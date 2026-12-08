package com.adacode.model;

import jakarta.persistence.*;

@Entity
@Table(name = "configuracoes")
public class Configuracao {
    @Id
    @Column(name = "chave", nullable = false)
    private String chave;

    @Column(columnDefinition = "LONGTEXT", nullable = false)
    private String valor;

    public String getChave() { return chave; }
    public void setChave(String chave) { this.chave = chave; }
    public String getValor() { return valor; }
    public void setValor(String valor) { this.valor = valor; }
}
