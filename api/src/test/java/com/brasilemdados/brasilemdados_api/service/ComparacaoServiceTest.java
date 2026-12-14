package com.brasilemdados.brasilemdados_api.service;

import com.brasilemdados.brasilemdados_api.exception.ParametroInvalidoException;
import com.brasilemdados.brasilemdados_api.model.Indicador;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

@ExtendWith(MockitoExtension.class)
class ComparacaoServiceTest {
    @InjectMocks
    private ComparacaoService comparacaoService;

    @Mock
    private IndicadorService indicadores;

    @Test
    void deveRetornarErroParaListaMaiorQueLimites() {
        List<Integer> ids = List.of(1, 2, 3, 4, 5);
        Indicador indicador = new Indicador();
        indicador.setId(1);
        indicador.setCodigo("habitantes");
        indicador.setNome("hab./km²");

        Assertions.assertThrows(ParametroInvalidoException.class, () -> comparacaoService.comparar(ids, 1));
    }

    @Test
    void deveRetornarErroParaListaMenorQueLimites() {
        List<Integer> ids = List.of(1, 1);
        Indicador indicador = new Indicador();
        indicador.setId(1);

        Assertions.assertThrows(ParametroInvalidoException.class, () -> comparacaoService.comparar(ids, 1));
    }

    //Para auxilio:
    private Indicador umIndicador(int id, String codigo, String unidade) {
        Indicador indicador = new Indicador();
        indicador.setId(id);
        indicador.setCodigo(codigo);
        indicador.setNome(codigo);
        indicador.setUnidadeDeMedida(unidade);
        indicador.setFonteIndicador("IBGE - Censo 2022");
        return indicador;
    }
}