package com.brasilemdados.brasilemdados_api.model;

import com.fasterxml.jackson.annotation.JsonValue;

public enum Regioes {
    NORTE("Norte"),
    NORDESTE("Nordeste"),
    SUDESTE("Sudeste"),
    SUL("Sul"),
    CENTROOESTE("Centro-Oeste");

    // Texto exatamente como o IBGE envia, como o ETL grava no banco e como a API devolve no JSON.
    private final String rotulo;

    Regioes(String rotulo) {
        this.rotulo = rotulo;
    }

    @JsonValue
    public String getRotulo() {
        return rotulo;
    }

    /** Aceita "Nordeste", "nordeste", "Centro-Oeste", "centrooeste", "CENTRO_OESTE"... */
    public static Regioes deRotulo(String texto) {
        String alvo = normalizar(texto);
        for (Regioes r : values()) {
            if (normalizar(r.rotulo).equals(alvo) || normalizar(r.name()).equals(alvo)) {
                return r;
            }
        }
        throw new IllegalArgumentException("Regiao desconhecida: " + texto);
    }

    private static String normalizar(String s) {
        return s == null ? "" : s.replaceAll("[^A-Za-z]", "").toLowerCase();
    }
}
