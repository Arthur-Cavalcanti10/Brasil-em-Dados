package com.brasilemdados.brasilemdados_api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.brasilemdados.brasilemdados_api.exception.ParametroInvalidoException;
import com.brasilemdados.brasilemdados_api.model.Regioes;
import com.brasilemdados.brasilemdados_api.model.Tipos;

class ParametrosTest {

    @Test
    void nivelPadraoEUf() {
        assertEquals(Tipos.UF, Parametros.nivel(null));
        assertEquals(Tipos.UF, Parametros.nivel("uf"));
        assertEquals(Tipos.MUNICIPIO, Parametros.nivel("Municipio"));
    }

    @Test
    void nivelInvalidoDaErro() {
        assertThrows(ParametroInvalidoException.class, () -> Parametros.nivel("bairro"));
    }

    @Test
    void regiaoVaziaNaoFiltra() {
        assertNull(Parametros.regiao(null));
        assertNull(Parametros.regiao("  "));
        assertEquals(Regioes.SUDESTE, Parametros.regiao("sudeste"));
    }

    @Test
    void limiteTemPadraoEFaixa() {
        assertEquals(10, Parametros.limite(null));
        assertEquals(25, Parametros.limite(25));
        assertThrows(ParametroInvalidoException.class, () -> Parametros.limite(0));
        assertThrows(ParametroInvalidoException.class, () -> Parametros.limite(101));
    }
}
