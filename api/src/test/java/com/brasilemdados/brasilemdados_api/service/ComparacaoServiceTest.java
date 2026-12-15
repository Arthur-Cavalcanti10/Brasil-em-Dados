package com.brasilemdados.brasilemdados_api.service;

import com.brasilemdados.brasilemdados_api.dto.ComparacaoDTO;
import com.brasilemdados.brasilemdados_api.dto.SerieLocalidadeDTO;
import com.brasilemdados.brasilemdados_api.exception.ParametroInvalidoException;
import com.brasilemdados.brasilemdados_api.model.Indicador;
import com.brasilemdados.brasilemdados_api.model.Localidade;
import com.brasilemdados.brasilemdados_api.model.Valor;
import com.brasilemdados.brasilemdados_api.repository.ValorRepository;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.BDDMockito;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class ComparacaoServiceTest {
    @InjectMocks
    private ComparacaoService comparacaoService;

    @Mock
    private IndicadorService indicadores;
    @Mock
    private ValorRepository valorRepository;
    @Mock
    private LocalidadeService localidades;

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

    @Test
    void deveManterLocalidadeSemValoresVazia() {
        Indicador indicador = umIndicador(1);
        Localidade recife = umaLocalidade(10, "Recife");
        Localidade olinda = umaLocalidade(11, "Olinda");
        Localidade carpina = umaLocalidade(12, "Carpina");

        BDDMockito.given(indicadores.buscar(1)).willReturn(indicador);
        BDDMockito.given(localidades.buscar(10)).willReturn(recife);
        BDDMockito.given(localidades.buscar(11)).willReturn(olinda);
        BDDMockito.given(localidades.buscar(12)).willReturn(carpina);

        BDDMockito.given(valorRepository.findComparacao(1, List.of(10, 11, 12))).willReturn(List.of(
                umValor(recife, 2020, "5"),
                umValor(recife, 2021, "7"),
                umValor(olinda, 2020,"3"),
                umValor(olinda, 2021, "4")
        ));

        ComparacaoDTO resultado = comparacaoService.comparar(List.of(10, 11, 12), 1);

        Assertions.assertEquals(3, resultado.series().size());

        SerieLocalidadeDTO seriesRecife = resultado.series().get(0);
        Assertions.assertEquals(10, seriesRecife.localidade().idIbge());
        Assertions.assertEquals(2, seriesRecife.pontos().size());
        Assertions.assertEquals(new BigDecimal("5"), seriesRecife.pontos().get(0).valor());

        SerieLocalidadeDTO seriesOlinda = resultado.series().get(1);
        Assertions.assertEquals(11, seriesOlinda.localidade().idIbge());
        Assertions.assertEquals(2, seriesOlinda.pontos().size());
        Assertions.assertEquals(new BigDecimal("3"), seriesOlinda.pontos().get(0).valor());

        SerieLocalidadeDTO seriesCarpina = resultado.series().get(2);
        Assertions.assertEquals(12, seriesCarpina.localidade().idIbge());
        Assertions.assertTrue(seriesCarpina.pontos().isEmpty());
    }

    //Para auxilio:
    private Indicador umIndicador(int id) {
        Indicador indicador = new Indicador();
        indicador.setId(id);
        indicador.setCodigo("habitantes");
        indicador.setNome("população");
        return indicador;
    }

    private Localidade umaLocalidade(int id, String nome) {
        Localidade localidade =  new Localidade();
        localidade.setNome(nome);
        localidade.setIdIbge(id);
        return localidade;
    }

    private Valor umValor(Localidade localidade, int ano, String valor) {
        Valor v = new Valor();
        v.setLocalidade(localidade);
        v.setAno((short) ano);
        v.setValor(new BigDecimal(valor));
        return v;
    }
}