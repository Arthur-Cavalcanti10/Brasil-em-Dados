package com.brasilemdados.brasilemdados_api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.brasilemdados.brasilemdados_api.dto.RankingDTO;
import com.brasilemdados.brasilemdados_api.exception.ParametroInvalidoException;
import com.brasilemdados.brasilemdados_api.exception.RecursoNaoEncontradoException;
import com.brasilemdados.brasilemdados_api.model.Indicador;
import com.brasilemdados.brasilemdados_api.model.Localidade;
import com.brasilemdados.brasilemdados_api.model.Regioes;
import com.brasilemdados.brasilemdados_api.model.Tipos;
import com.brasilemdados.brasilemdados_api.model.Valor;
import com.brasilemdados.brasilemdados_api.repository.ValorRepository;

@ExtendWith(MockitoExtension.class)
class RankingServiceTest {
    private static final Short ANO = 2022;
    @Mock
    private IndicadorService indicadores;
    @Mock
    private ValorRepository valores;
    @InjectMocks
    private RankingService service;

    @BeforeEach
    void setUp() {
        service = new RankingService(indicadores, valores);
    }

    @Test
    void maioresEMenoresVemNaOrdemCerta() {
        preparaIndicador(1, "densidade", "hab./km²");
        when(valores.findPorIndicadorAnoTipo(1, ANO, Tipos.UF)).thenReturn(List.of(
                valor(1, "Distrito Federal", "DF", Regioes.CENTROOESTE, "500"),
                valor(2, "Rio de Janeiro", "RJ", Regioes.SUDESTE, "400"),
                valor(3, "Pernambuco", "PE", Regioes.NORDESTE, "90"),
                valor(4, "Acre", "AC", Regioes.NORTE, "5"),
                valor(5, "Roraima", "RR", Regioes.NORTE, "2")));

        RankingDTO ranking = service.ranking(1, null, "uf", null, 2);

        assertEquals(2, ranking.maiores().size());
        assertEquals("Distrito Federal", ranking.maiores().get(0).nome());
        assertEquals(1, ranking.maiores().get(0).posicao());
        assertEquals("Rio de Janeiro", ranking.maiores().get(1).nome());
        assertEquals(2, ranking.maiores().get(1).posicao());
        assertEquals(2, ranking.menores().size());
        assertEquals("Roraima", ranking.menores().get(0).nome());
        assertEquals(5, ranking.menores().get(0).posicao());
        assertEquals("Acre", ranking.menores().get(1).nome());
        assertEquals(4, ranking.menores().get(1).posicao());
    }

    @Test
    void limiteMaiorQueOTotalDevolveTodos() {
        preparaIndicador(1, "area", "km²");
        when(valores.findPorIndicadorAnoTipo(1, ANO, Tipos.UF)).thenReturn(List.of(
                valor(1, "Amazonas", "AM", Regioes.NORTE, "1559000"),
                valor(2, "Para", "PA", Regioes.NORTE, "1245000"),
                valor(3, "Sergipe", "SE", Regioes.NORDESTE, "21900")));

        RankingDTO ranking = service.ranking(1, null, "uf", null, 10);

        assertEquals(3, ranking.maiores().size());
        assertEquals(3, ranking.menores().size());
    }

    @Test
    void filtroDeRegiaoMantemSoARegiaoPedida() {
        preparaIndicador(1, "populacao", "hab.");
        when(valores.findPorIndicadorAnoTipo(1, ANO, Tipos.UF)).thenReturn(List.of(
                valor(1, "Sao Paulo", "SP", Regioes.SUDESTE, "44000000"),
                valor(2, "Bahia", "BA", Regioes.NORDESTE, "14000000"),
                valor(3, "Pernambuco", "PE", Regioes.NORDESTE, "9000000"),
                valor(4, "Parana", "PR", Regioes.SUL, "11000000")));

        RankingDTO ranking = service.ranking(1, null, "uf", "Nordeste", 10);

        assertEquals("Nordeste", ranking.regiao());
        assertEquals(2, ranking.maiores().size());
        assertEquals("Bahia", ranking.maiores().get(0).nome());
        // A posicao e contada dentro da regiao filtrada.
        assertEquals(1, ranking.maiores().get(0).posicao());
        assertEquals("Pernambuco", ranking.maiores().get(1).nome());
    }

    @Test
    void semFiltroARegiaoDoResultadoEhNula() {
        preparaIndicador(1, "populacao", "hab.");
        when(valores.findPorIndicadorAnoTipo(1, ANO, Tipos.UF)).thenReturn(List.of(
                valor(1, "Sao Paulo", "SP", Regioes.SUDESTE, "44000000")));

        RankingDTO ranking = service.ranking(1, null, "uf", null, 10);

        assertNull(ranking.regiao());
        assertEquals("uf", ranking.nivel());
        assertEquals(ANO, ranking.ano());
        assertEquals("populacao", ranking.indicador().codigo());
    }

    @Test
    void rankingVazioNaoQuebra() {
        preparaIndicador(1, "populacao", "hab.");
        when(valores.findPorIndicadorAnoTipo(1, ANO, Tipos.UF)).thenReturn(List.of());

        RankingDTO ranking = service.ranking(1, null, "uf", null, 10);

        assertEquals(0, ranking.maiores().size());
        assertEquals(0, ranking.menores().size());
    }

    @Test
    void nivelInvalidoDaErro() {
        assertThrows(ParametroInvalidoException.class,
                () -> service.ranking(1, null, "bairro", null, 10));
    }

    @Test
    void indicadorInexistenteDaErro() {
        when(indicadores.buscar(99)).thenThrow(new RecursoNaoEncontradoException("Indicador 99 nao encontrado."));

        assertThrows(RecursoNaoEncontradoException.class,
                () -> service.ranking(99, null, "uf", null, 10));
    }

    @Test
    void anoInformadoEhRepassadoAoRepositorio() {
        Short anoPedido = 2010;
        when(indicadores.buscar(1)).thenReturn(umIndicador(1, "populacao", "hab."));
        when(indicadores.anoOuUltimo(1, anoPedido)).thenReturn(anoPedido);
        when(valores.findPorIndicadorAnoTipo(1, anoPedido, Tipos.UF)).thenReturn(List.of(
                valor(1, "Sao Paulo", "SP", Regioes.SUDESTE, "37000000")));

        RankingDTO ranking = service.ranking(1, anoPedido, "uf", null, 10);

        assertEquals(anoPedido, ranking.ano());
        assertEquals(1, ranking.maiores().size());
    }

    @Test
    void limiteForaDaFaixaDaErro() {
        assertThrows(ParametroInvalidoException.class,
                () -> service.ranking(1, null, "uf", null, 0));
        assertThrows(ParametroInvalidoException.class,
                () -> service.ranking(1, null, "uf", null, 101));
    }

    @Test
    void regiaoInvalidaDaErro() {
        assertThrows(ParametroInvalidoException.class,
                () -> service.ranking(1, null, "uf", "Atlantida", 10));
    }

    //Para auxílio:

    private void preparaIndicador(int id, String codigo, String unidade) {
        when(indicadores.buscar(id)).thenReturn(umIndicador(id, codigo, unidade));
        when(indicadores.anoOuUltimo(id, null)).thenReturn(ANO);
    }

    private Indicador umIndicador(int id, String codigo, String unidade) {
        Indicador indicador = new Indicador();
        indicador.setId(id);
        indicador.setCodigo(codigo);
        indicador.setNome(codigo);
        indicador.setUnidadeDeMedida(unidade);
        indicador.setFonteIndicador("IBGE - Censo 2022");
        return indicador;
    }

    private Valor valor(int idLocalidade, String nome, String uf, Regioes regiao, String numero) {
        Localidade l = new Localidade();
        l.setIdIbge(idLocalidade);
        l.setNome(nome);
        l.setUfSigla(uf);
        l.setTipo(Tipos.UF);
        l.setRegiao(regiao);

        Valor v = new Valor();
        v.setLocalidade(l);
        v.setAno(ANO);
        v.setValor(new BigDecimal(numero));
        return v;
    }
}