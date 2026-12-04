package com.brasilemdados.brasilemdados_api.model;

import java.io.Serializable;
import java.util.Objects;

public class ValorId implements Serializable {
    private Long localidade;
    private Long indicador;
    private int ano;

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
