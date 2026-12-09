package com.brasilemdados.brasilemdados_api.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "valor")
@IdClass(ValorId.class)
public class Valor {
    @Id
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_localidade")
    private Localidade localidade;

    @Id
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_indicador")
    private Indicador indicador;

    @Id
    private Short ano;

    @Column(nullable = false, precision = 18, scale = 4)
    private BigDecimal valor;

    public Localidade getLocalidade() { return localidade; }
    public void setLocalidade(Localidade localidade) { this.localidade = localidade; }

    public Indicador getIndicador() { return indicador; }
    public void setIndicador(Indicador indicador) { this.indicador = indicador; }

    public Short getAno() { return ano; }
    public void setAno(Short ano) { this.ano = ano; }

    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }
}
