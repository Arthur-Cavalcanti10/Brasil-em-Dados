package com.brasilemdados.brasilemdados_api.controller;

import com.brasilemdados.brasilemdados_api.dto.MapaDTO;
import com.brasilemdados.brasilemdados_api.exception.ParametroInvalidoException;
import com.brasilemdados.brasilemdados_api.exception.RecursoNaoEncontradoException;
import com.brasilemdados.brasilemdados_api.mapper.Mapeador;
import com.brasilemdados.brasilemdados_api.model.Indicador;
import com.brasilemdados.brasilemdados_api.service.MapaService;
import org.junit.jupiter.api.Test;
import org.mockito.BDDMockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(MapaController.class)
class MapaControllerTest {

    @MockitoBean
    private MapaService mapaService;

    @Autowired
    private MockMvc mvc;

    @Test
    public void deveRetornar404ParaIndicadorInvalido() throws Exception {
        // ARRANGE
        BDDMockito.given(mapaService.mapa(999, null, "uf"))
                .willThrow(new RecursoNaoEncontradoException("Indicador 999 nao encontrado."));

        // ACT + ASSERT
        mvc.perform(get("/mapa/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    public void deveRetornar400ParaNivelInvalido() throws Exception {
        BDDMockito.given(mapaService.mapa(999, (short) 2020, "bairro"))
                .willThrow(new ParametroInvalidoException("Parametro 'nivel' invalido: use 'uf' ou 'municipio'."));

        mvc.perform(get("/mapa/999")
                        .param("ano", "2020")
                        .param("nivel", "bairro"))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void deveRetornar200ParaNivelUFQuandoVazio() throws Exception {
        mvc.perform(get("/mapa/999")
                    .param("ano", "2020")
                    .param("nivel", ""))
            .andExpect(status().isOk());

        //Se o nível vier diferente de "uf", falha
        BDDMockito.then(mapaService).should().mapa(999, (short) 2020, "uf");
    }

    @Test
    public void deveRetornar200ParaNivelPreenchido() throws Exception {
        Indicador indicador = new Indicador();
        indicador.setId(999);
        indicador.setNome("Indicador de teste");

        BDDMockito.given(mapaService.mapa(999, (short) 2020, "municipio"))
                .willReturn(new MapaDTO(Mapeador.paraDTO(indicador), (short) 2020, "municipio", null, null, List.of()));

        //Confere status code e o que sai do service
        mvc.perform(get("/mapa/999")
                        .param("ano", "2020")
                        .param("nivel", "municipio"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.indicador.nome").value("Indicador de teste"))
                .andExpect(jsonPath("$.ano").value(2020));

        BDDMockito.then(mapaService).should().mapa(999, (short) 2020, "municipio");
    }
}