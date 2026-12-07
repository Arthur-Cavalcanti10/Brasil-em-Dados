package com.brasilemdados.brasilemdados_api.model;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;

@Entity
public class Valor {
    @ManyToOne(fetch = FetchType.LAZY)
    private Localidade localidade;
    @ManyToOne(fetch = FetchType.LAZY)
    private Indicador indicador;
    private int ano;
    private double valor;
}
