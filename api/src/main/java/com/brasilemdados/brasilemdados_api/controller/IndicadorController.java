package com.brasilemdados.brasilemdados_api.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.brasilemdados.brasilemdados_api.dto.IndicadorDTO;
import com.brasilemdados.brasilemdados_api.dto.RankingDTO;
import com.brasilemdados.brasilemdados_api.service.IndicadorService;
import com.brasilemdados.brasilemdados_api.service.RankingService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/indicadores")
@Tag(name = "Indicadores")
public class IndicadorController {

    private final IndicadorService indicadores;
    private final RankingService ranking;

    public IndicadorController(IndicadorService indicadores, RankingService ranking) {
        this.indicadores = indicadores;
        this.ranking = ranking;
    }

    @GetMapping
    @Operation(summary = "Lista os indicadores disponiveis")
    public List<IndicadorDTO> listar() {
        return indicadores.listar();
    }

    @GetMapping("/{id}/ranking")
    @Operation(summary = "Ranking de um indicador: os maiores e os menores valores",
            description = "Sem 'ano', usa o ano mais recente com dados. 'nivel' aceita uf ou municipio. "
                    + "'regiao' e opcional (Norte, Nordeste, Sudeste, Sul, Centro-Oeste). 'limite' vai de 1 a 100.")
    public RankingDTO ranking(@PathVariable Integer id,
                              @RequestParam(required = false) Short ano,
                              @RequestParam(defaultValue = "uf") String nivel,
                              @RequestParam(required = false) String regiao,
                              @RequestParam(defaultValue = "10") Integer limite) {
        return ranking.ranking(id, ano, nivel, regiao, limite);
    }
}
