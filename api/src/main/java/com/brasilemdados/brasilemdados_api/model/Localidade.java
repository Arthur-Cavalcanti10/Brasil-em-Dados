package com.brasilemdados.brasilemdados_api.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class Localidade {
    @Id
    private Long idIbge;
    private String nome;
    private Tipos tipo;
    private String ufSigla;
    private Long idUf;
    private Regioes Regiao;
}
