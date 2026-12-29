package com.brasilemdados.brasilemdados_api.service;

import com.brasilemdados.brasilemdados_api.dto.MapaDTO;
import com.brasilemdados.brasilemdados_api.exception.RecursoNaoEncontradoException;
import com.brasilemdados.brasilemdados_api.model.Indicador;
import com.brasilemdados.brasilemdados_api.model.Localidade;
import com.brasilemdados.brasilemdados_api.model.Tipos;
import com.brasilemdados.brasilemdados_api.model.Valor;
import com.brasilemdados.brasilemdados_api.repository.ValorRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.BDDMockito;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class MapaServiceTest {

    @InjectMocks
    private MapaService mapaService;
    @Mock
    private IndicadorService indicadorService;
    @Mock
    private ValorRepository valorRepository;

    @Test
    public void erroAoBuscatIndicador() {
        //Arrange
        BDDMockito.given(indicadorService.buscar(1)).willThrow(new RecursoNaoEncontradoException("Indicador não existe."));

        //Act + Assert
        Assertions.assertThrows(RecursoNaoEncontradoException.class, () -> mapaService.mapa(1, (short) 2020, "uf"));

        //Verifica se os métodos posteriores não foram chamados
        BDDMockito.then(indicadorService).should(BDDMockito.never()).anoOuUltimo(1, (short) 2020);
    }

    @Test
    public void deveRetornarMapaDtoParaAnoDado() {
        Indicador areaRegiao = umIndicador(1, "Área Região");

        Localidade recife = umaLocalidade(10, "PE", "Recife");
        Localidade olinda = umaLocalidade(20, "PE", "Olinda");
        Localidade carpina = umaLocalidade(30, "PE", "Carpina");

        Valor valoresRecife = umValor(areaRegiao, recife, "10");
        Valor valoresOlinda = umValor(areaRegiao, olinda, "5");
        Valor valoresCarpina = umValor(areaRegiao, carpina, "7");

        List<Valor> valores = new ArrayList<>();
        valores.add(valoresRecife);
        valores.add(valoresOlinda);
        valores.add(valoresCarpina);

        BDDMockito.given(indicadorService.buscar(1)).willReturn(areaRegiao);
        BDDMockito.given(indicadorService.anoOuUltimo(1, (short) 2020)).willReturn((short) 2020);
        BDDMockito.given(valorRepository.findPorIndicadorAnoTipo(1, (short) 2020, Tipos.UF)).willReturn(valores);

        MapaDTO resultado = mapaService.mapa(1, (short) 2020, "uf");

        Assertions.assertAll("Verifica máximos e mínimos de MapaDto",
                () -> Assertions.assertEquals(new BigDecimal("5"), resultado.minimo()),
                () -> Assertions.assertEquals(new BigDecimal("10"), resultado.maximo())
        );

        Assertions.assertAll("Verifica indicador, ano e tipo de MapaDto",
                () -> Assertions.assertEquals(areaRegiao.getId(), resultado.indicador().id()),
                () -> Assertions.assertEquals(areaRegiao.getCodigo(), resultado.indicador().codigo()),
                () -> Assertions.assertEquals(areaRegiao.getNome(), resultado.indicador().nome()),
                () -> Assertions.assertEquals(areaRegiao.getUnidadeDeMedida(), resultado.indicador().unidade()),
                () -> Assertions.assertEquals(areaRegiao.getFonteIndicador(), resultado.indicador().fonte()),
                () -> Assertions.assertEquals(areaRegiao.getTabelaOrigem(), resultado.indicador().tabelaOrigem()),
                () -> Assertions.assertEquals(areaRegiao.getVariavelOrigem(), resultado.indicador().variavelOrigem()),
                () -> Assertions.assertEquals((short) 2020, resultado.ano()),
                () -> Assertions.assertEquals("uf", resultado.nivel())
        );

        Assertions.assertAll("Verifica atributos de 'recife' em MapaItemDto",
                () -> Assertions.assertEquals(10, resultado.itens().get(0).idLocalidade()),
                () -> Assertions.assertEquals("Recife", resultado.itens().get(0).nome()),
                () -> Assertions.assertEquals("PE", resultado.itens().get(0).ufSigla()),
                () -> Assertions.assertEquals(new BigDecimal("10"), resultado.itens().get(0).valor())
        );

        Assertions.assertAll("Verifica atributos de 'olinda' em MapaItemDto",
                () -> Assertions.assertEquals(20, resultado.itens().get(1).idLocalidade()),
                () -> Assertions.assertEquals("Olinda", resultado.itens().get(1).nome()),
                () -> Assertions.assertEquals("PE", resultado.itens().get(1).ufSigla()),
                () -> Assertions.assertEquals(new BigDecimal("5"), resultado.itens().get(1).valor())
        );

        Assertions.assertAll("Verifica atributos de 'carpina' em MapaItemDto",
                () -> Assertions.assertEquals(30, resultado.itens().get(2).idLocalidade()),
                () -> Assertions.assertEquals("Carpina", resultado.itens().get(2).nome()),
                () -> Assertions.assertEquals("PE", resultado.itens().get(2).ufSigla()),
                () -> Assertions.assertEquals(new BigDecimal("7"), resultado.itens().get(2).valor())
        );
    }

    @Test
    public void deveRetornarMapaParaUltimoAnoRegistradoQuandoAnoDadoNaoExiste() {
        Indicador areaRegiao = umIndicador(1, "Área Região");

        Localidade recife = umaLocalidade(10, "PE", "Recife");
        Localidade olinda = umaLocalidade(20, "PE", "Olinda");
        Localidade carpina = umaLocalidade(30, "PE", "Carpina");

        Valor valoresRecife = umValor(areaRegiao, recife, "12");
        Valor valoresOlinda = umValor(areaRegiao, olinda, "6");
        Valor valoresCarpina = umValor(areaRegiao, carpina, "5");

        List<Valor> valores = new ArrayList<>();
        valores.add(valoresRecife);
        valores.add(valoresOlinda);
        valores.add(valoresCarpina);

        BDDMockito.given(indicadorService.buscar(1)).willReturn(areaRegiao);
        BDDMockito.given(indicadorService.anoOuUltimo(1, null)).willReturn((short) 2018);
        BDDMockito.given(valorRepository.findPorIndicadorAnoTipo(1, (short) 2018, Tipos.UF)).willReturn(valores);

        MapaDTO resultado = mapaService.mapa(1, null, "uf");

        Assertions.assertAll("Verifica máximos e mínimos de MapaDto",
                () -> Assertions.assertEquals(new BigDecimal("5"), resultado.minimo()),
                () -> Assertions.assertEquals(new BigDecimal("12"), resultado.maximo())
        );

        Assertions.assertAll("Verifica indicador, ano e tipo de MapaDto",
                () -> Assertions.assertEquals(areaRegiao.getId(), resultado.indicador().id()),
                () -> Assertions.assertEquals(areaRegiao.getNome(), resultado.indicador().nome()),
                () -> Assertions.assertEquals((short) 2018, resultado.ano()),
                () -> Assertions.assertEquals("uf", resultado.nivel())
        );

        Assertions.assertAll("Verifica atributos de 'recife' em MapaItemDto",
                () -> Assertions.assertEquals(10, resultado.itens().get(0).idLocalidade()),
                () -> Assertions.assertEquals("Recife", resultado.itens().get(0).nome()),
                () -> Assertions.assertEquals("PE", resultado.itens().get(0).ufSigla()),
                () -> Assertions.assertEquals(new BigDecimal("12"), resultado.itens().get(0).valor())
        );

        Assertions.assertAll("Verifica atributos de 'olinda' em MapaItemDto",
                () -> Assertions.assertEquals(20, resultado.itens().get(1).idLocalidade()),
                () -> Assertions.assertEquals("Olinda", resultado.itens().get(1).nome()),
                () -> Assertions.assertEquals("PE", resultado.itens().get(1).ufSigla()),
                () -> Assertions.assertEquals(new BigDecimal("6"), resultado.itens().get(1).valor())
        );

        Assertions.assertAll("Verifica atributos de 'carpina' em MapaItemDto",
                () -> Assertions.assertEquals(30, resultado.itens().get(2).idLocalidade()),
                () -> Assertions.assertEquals("Carpina", resultado.itens().get(2).nome()),
                () -> Assertions.assertEquals("PE", resultado.itens().get(2).ufSigla()),
                () -> Assertions.assertEquals(new BigDecimal("5"), resultado.itens().get(2).valor())
        );
    }

    @Test
    public void deveRetornarErroParaIndicadorSemvaloresRegistrados() {
    BDDMockito.given(indicadorService.anoOuUltimo(1 ,null)).willThrow(new RecursoNaoEncontradoException("O indicador " + 1 + " ainda nao tem valores carregados."));

    Assertions.assertThrows(RecursoNaoEncontradoException.class, () -> mapaService.mapa(1, null, "uf"));

    BDDMockito.then(valorRepository).shouldHaveNoInteractions();
    }

    @Test
    public void deveRetornarMapaComListaVaziaParaNivelSemValoresAtribuidos() {
        Indicador areaRegiao = umIndicador(1, "Área Região");

        List<Valor> valores = new ArrayList<>();

        BDDMockito.given(indicadorService.buscar(1)).willReturn(areaRegiao);
        BDDMockito.given(indicadorService.anoOuUltimo(1, (short) 2020)).willReturn((short) 2020);
        BDDMockito.given(valorRepository.findPorIndicadorAnoTipo(1, (short) 2020, Tipos.UF)).willReturn(valores);

        MapaDTO resultado = mapaService.mapa(1, (short) 2020, "uf");

        Assertions.assertAll("Verifica máximos e mínimos de MapaDto",
                () -> Assertions.assertNull(resultado.minimo()),
                () -> Assertions.assertNull(resultado.maximo())
        );

        Assertions.assertAll("Verifica indicador, ano e tipo de MapaDto",
                () -> Assertions.assertEquals(areaRegiao.getId(), resultado.indicador().id()),
                () -> Assertions.assertEquals(areaRegiao.getNome(), resultado.indicador().nome()),
                () -> Assertions.assertEquals((short) 2020, resultado.ano()),
                () -> Assertions.assertEquals("uf", resultado.nivel())
        );

        //Lista vazia para o nível 'uf'
        Assertions.assertEquals(0 , resultado.itens().size());
    }

    public Indicador umIndicador(int id, String nome) {
        Indicador indicador = new Indicador();
        indicador.setId(id);
        indicador.setNome(nome);

        return indicador;
    }

    public Localidade umaLocalidade(int id, String sigla, String nome) {
        Localidade localidade = new Localidade();
        localidade.setIdIbge(id);
        localidade.setUfSigla(sigla);
        localidade.setNome(nome);

        return localidade;
    }

    public Valor umValor(Indicador indicador, Localidade localidade, String valor) {
        Valor v = new Valor();
        v.setIndicador(indicador);
        v.setLocalidade(localidade);
        v.setValor(new BigDecimal(valor));

        return v;
    }
}