package com.brasilemdados.brasilemdados_api.model;

import java.io.Serializable;
import java.util.Objects;

/** Chave composta de Valor. Os nomes e tipos dos campos precisam bater com os de Valor. */
public class ValorId implements Serializable {
    private Integer localidade;
    private Integer indicador;
    private Short ano;

    public ValorId() {
    }

    public ValorId(Integer localidade, Integer indicador, Short ano) {
        this.localidade = localidade;
        this.indicador = indicador;
        this.ano = ano;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        ValorId that = (ValorId) obj;
        return Objects.equals(localidade, that.localidade) &&
                Objects.equals(indicador, that.indicador) &&
                Objects.equals(ano, that.ano);
    }

    @Override
    public int hashCode() {
        return Objects.hash(localidade, indicador, ano);
    }
}
