package com.brasilemdados.brasilemdados_api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "localidade")
public class Localidade {
    @Id
    @Column(name = "id_ibge")
    private Integer idIbge;

    @Column(nullable = false)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Tipos tipo;

    @Column(name = "uf_sigla", nullable = false)
    private String ufSigla;

    @Column(name = "id_uf", nullable = false)
    private Integer idUf;

    @Convert(converter = RegioesConverter.class)
    @Column(nullable = false)
    private Regioes regiao;

    public Integer getIdIbge() { return idIbge; }
    public void setIdIbge(Integer idIbge) {
         this.idIbge = idIbge; 
        }

    public String getNome() { 
        return nome; 
    }
    public void setNome(String nome) {
         this.nome = nome; 
        }

    public Tipos getTipo() { return tipo; }
    public void setTipo(Tipos tipo) { this.tipo = tipo; }

    public String getUfSigla() { return ufSigla; }
    public void setUfSigla(String ufSigla) { this.ufSigla = ufSigla; }

    public Integer getIdUf() { return idUf; }
    public void setIdUf(Integer idUf) { this.idUf = idUf; }

    public Regioes getRegiao() { return regiao; }
    public void setRegiao(Regioes regiao) { this.regiao = regiao; }
}
