package com.brasilemdados.brasilemdados_api.model;

public enum Regioes {
    NORTE("Norte"),
    NORDESTE("Nordeste"),
    SUDESTE("Sudeste"),
    SUL("Sul"),
    CENTROOESTE("Centro-Oeste");

    // Texto exatamente como o IBGE envia e como o ETL grava no banco.
    private final String rotulo;

    Regioes(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }

    public static Regioes deRotulo(String rotulo) {
        for (Regioes r : values()) {
            if (r.rotulo.equalsIgnoreCase(rotulo)) {
                return r;
            }
        }
        throw new IllegalArgumentException("Regiao desconhecida: " + rotulo);
    }
}
