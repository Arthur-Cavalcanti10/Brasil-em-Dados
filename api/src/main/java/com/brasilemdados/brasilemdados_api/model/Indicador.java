package com.brasilemdados.brasilemdados_api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "indicador")
public class Indicador {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true)
    private String codigo;

    @Column(nullable = false)
    private String nome;

    @Column(name = "unidade", nullable = false)
    private String unidadeDeMedida;

    @Column(name = "fonte", nullable = false)
    private String fonteIndicador;

    @Column(name = "tabela_origem")
    private String tabelaOrigem; // Ex: SIDRA - tabela 4714

    @Column(name = "variavel_origem")
    private String variavelOrigem; // Ex: 93

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getUnidadeDeMedida() { return unidadeDeMedida; }
    public void setUnidadeDeMedida(String unidadeDeMedida) { this.unidadeDeMedida = unidadeDeMedida; }

    public String getFonteIndicador() { return fonteIndicador; }
    public void setFonteIndicador(String fonteIndicador) { this.fonteIndicador = fonteIndicador; }

    public String getTabelaOrigem() { return tabelaOrigem; }
    public void setTabelaOrigem(String tabelaOrigem) { this.tabelaOrigem = tabelaOrigem; }

    public String getVariavelOrigem() { return variavelOrigem; }
    public void setVariavelOrigem(String variavelOrigem) { this.variavelOrigem = variavelOrigem; }
}
