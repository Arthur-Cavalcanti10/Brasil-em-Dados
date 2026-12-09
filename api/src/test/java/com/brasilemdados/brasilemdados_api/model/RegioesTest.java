package com.brasilemdados.brasilemdados_api.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class RegioesTest {

    @Test
    void aceitaOsNomesDoIbgeEVariacoes() {
        assertEquals(Regioes.NORDESTE, Regioes.deRotulo("Nordeste"));
        assertEquals(Regioes.NORDESTE, Regioes.deRotulo("nordeste"));
        assertEquals(Regioes.CENTROOESTE, Regioes.deRotulo("Centro-Oeste"));
        assertEquals(Regioes.CENTROOESTE, Regioes.deRotulo("CENTROOESTE"));
    }

    @Test
    void rejeitaRegiaoDesconhecida() {
        assertThrows(IllegalArgumentException.class, () -> Regioes.deRotulo("Atlantida"));
    }

    @Test
    void conversorIdaEVolta() {
        RegioesConverter conversor = new RegioesConverter();
        assertEquals("Centro-Oeste", conversor.convertToDatabaseColumn(Regioes.CENTROOESTE));
        assertEquals(Regioes.SUL, conversor.convertToEntityAttribute("Sul"));
    }
}
