package com.brasilemdados.brasilemdados_api.service;

import java.util.Locale;

import com.brasilemdados.brasilemdados_api.exception.ParametroInvalidoException;
import com.brasilemdados.brasilemdados_api.model.Regioes;
import com.brasilemdados.brasilemdados_api.model.Tipos;

/** Validacao e conversao dos parametros de texto que chegam pela URL. */
public final class Parametros {

    public static final int LIMITE_PADRAO = 10;
    public static final int LIMITE_MAXIMO = 100;

    private Parametros() {
    }

    /** "uf" ou "municipio" (sem diferenciar maiusculas). Vazio vale UF. */
    public static Tipos nivel(String nivel) {
        if (nivel == null || nivel.isBlank()) {
            return Tipos.UF;
        }
        try {
            return Tipos.valueOf(nivel.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new ParametroInvalidoException("Parametro 'nivel' invalido: use 'uf' ou 'municipio'.");
        }
    }

    /** Vazio significa "sem filtro de regiao". */
    public static Regioes regiao(String regiao) {
        if (regiao == null || regiao.isBlank()) {
            return null;
        }
        try {
            return Regioes.deRotulo(regiao);
        } catch (IllegalArgumentException e) {
            throw new ParametroInvalidoException(
                    "Parametro 'regiao' invalido: use Norte, Nordeste, Sudeste, Sul ou Centro-Oeste.");
        }
    }

    public static int limite(Integer limite) {
        if (limite == null) {
            return LIMITE_PADRAO;
        }
        if (limite < 1 || limite > LIMITE_MAXIMO) {
            throw new ParametroInvalidoException(
                    "Parametro 'limite' deve estar entre 1 e " + LIMITE_MAXIMO + ".");
        }
        return limite;
    }
}
