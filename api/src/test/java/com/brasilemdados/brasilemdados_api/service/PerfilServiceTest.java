package com.brasilemdados.brasilemdados_api.service;

import com.brasilemdados.brasilemdados_api.dto.PerfilDTO;
import com.brasilemdados.brasilemdados_api.dto.SerieIndicadorDTO;
import com.brasilemdados.brasilemdados_api.exception.RecursoNaoEncontradoException;
import com.brasilemdados.brasilemdados_api.model.Indicador;
import com.brasilemdados.brasilemdados_api.model.Localidade;
import com.brasilemdados.brasilemdados_api.model.Valor;
import com.brasilemdados.brasilemdados_api.repository.ValorRepository;
import jakarta.persistence.criteria.CriteriaBuilder;
import org.checkerframework.checker.units.qual.A;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.BDDMockito;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.AbstractSet;
import java.util.ArrayList;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class PerfilServiceTest {
    @InjectMocks
    PerfilService perfilService;
    @Mock
    LocalidadeService localidadeService;
    @Mock
    ValorRepository valorRepository;

    @Test
    void deveRetornarErroQuandoLocalidadeNaoExiste() {
        BDDMockito.given(localidadeService.buscar(1)).willThrow(new RecursoNaoEncontradoException("Localidade de id 1 não encontrada"));

        Assertions.assertThrows(RecursoNaoEncontradoException.class, () -> perfilService.perfil(1));

        //Garante que o metodo não é chamado:
        BDDMockito.then(valorRepository).should(BDDMockito.never()).findPerfil(BDDMockito.any());
    }

    @Test
    void deveRetornarPerfilDTOPreenchidoComOrdemEValoresCorretos() {
        Indicador populacao = umIndicador(1);
        Indicador densidadeDem = umIndicador(2);
        Indicador areaRegiao = umIndicador(3);
        Localidade recife = new Localidade();
        recife.setIdIbge(10);


        Valor valorPopulacao1 = umValor(populacao, 2020, "10", recife);
        Valor valorPopulacao2 = umValor(populacao, 2021, "13", recife);
        Valor valorDensidadeDem1 = umValor(densidadeDem, 2021, "11", recife);
        Valor valorAreaRegiao1 = umValor(areaRegiao, 2020, "10", recife);

        List<Valor> valoresRecife = new ArrayList<>();
        valoresRecife.add(valorPopulacao1);
        valoresRecife.add(valorPopulacao2);
        valoresRecife.add(valorDensidadeDem1);
        valoresRecife.add(valorAreaRegiao1);

        BDDMockito.given(localidadeService.buscar(10)).willReturn(recife);
        BDDMockito.given(valorRepository.findPerfil(10)).willReturn(valoresRecife);

        PerfilDTO resultado = perfilService.perfil(10);

        Assertions.assertAll("Validação do tamanho e id do resultado.",
                () -> Assertions.assertEquals(3, resultado.indicadores().size()),
                () -> Assertions.assertEquals(10, resultado.localidade().idIbge())
        );

        SerieIndicadorDTO seriePopulacao = resultado.indicadores().get(0);
        SerieIndicadorDTO serieDensidadeDem = resultado.indicadores().get(1);
        SerieIndicadorDTO seriesAreaRegiao = resultado.indicadores().get(2);

        Assertions.assertAll("Validação do indicador 'populacao'",
                () -> Assertions.assertEquals(1, seriePopulacao.indicador().id()),
                () -> Assertions.assertEquals(2, seriePopulacao.pontos().size()),
                () -> Assertions.assertEquals((short) 2020, seriePopulacao.pontos().get(0).ano()),
                () -> Assertions.assertEquals(new BigDecimal(10), seriePopulacao.pontos().get(0).valor()),
                () -> Assertions.assertEquals((short) 2021, seriePopulacao.pontos().get(1).ano()),
                () -> Assertions.assertEquals(new BigDecimal("13"), seriePopulacao.pontos().get(1).valor())
        );

        Assertions.assertAll("Validação do indicador 'densidadeDem'",
                () -> Assertions.assertEquals(2, serieDensidadeDem.indicador().id()),
                () -> Assertions.assertEquals(1, serieDensidadeDem.pontos().size()),
                () -> Assertions.assertEquals((short) 2021, serieDensidadeDem.pontos().get(0).ano()),
                () -> Assertions.assertEquals(new BigDecimal("11"), serieDensidadeDem.pontos().get(0).valor())
        );

        Assertions.assertAll("Validação do indicador 'areaRegiao'",
                () -> Assertions.assertEquals(3, seriesAreaRegiao.indicador().id()),
                () -> Assertions.assertEquals(1, seriesAreaRegiao.pontos().size()),
                () -> Assertions.assertEquals((short) 2020, seriesAreaRegiao.pontos().get(0).ano()),
                () -> Assertions.assertEquals(new BigDecimal("10"), seriesAreaRegiao.pontos().get(0).valor())
        );
    }

    @Test
    void deveRetornarPerfilDTOComListaVaziaELocalidadePreenchida() {
        Localidade recife = new Localidade();
        recife.setIdIbge(10);

        List<Valor> valoresRecife = new ArrayList<>();

        BDDMockito.given(localidadeService.buscar(10)).willReturn(recife);
        BDDMockito.given(valorRepository.findPerfil(10)).willReturn(valoresRecife);

        PerfilDTO resultado = perfilService.perfil(10);

        Assertions.assertEquals(0, resultado.indicadores().size());
        Assertions.assertEquals(10, resultado.localidade().idIbge());
    }

    //Para auxílio:

    private Valor umValor(Indicador indicador, int ano, String valor, Localidade localidade) {
        Valor v = new Valor();
        v.setIndicador(indicador);
        v.setAno((short) ano);
        v.setValor(new BigDecimal(valor));
        v.setLocalidade(localidade);

        return v;
    }

    private Indicador umIndicador(int id) {
        Indicador indicador = new Indicador();
        indicador.setId(id);

        return indicador;
    }
}