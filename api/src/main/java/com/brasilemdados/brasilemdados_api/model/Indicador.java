package com.brasilemdados.brasilemdados_api.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class Indicador {
    @Id
    private Long id;
    private String nome;
    private String unidadeDeMedida;
    private String fonteIndicador;
    private String tabelaOrigem; //Ex: SINDRA - Tabela 10051 - Variavel 1334.
}
