package com.brasilemdados.brasilemdados_api.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.brasilemdados.brasilemdados_api.dto.MapaDTO;
import com.brasilemdados.brasilemdados_api.service.MapaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "Mapa")
public class MapaController {

    private final MapaService mapa;

    public MapaController(MapaService mapa) {
        this.mapa = mapa;
    }

    @GetMapping("/mapa/{indicador}")
    @Operation(summary = "Valores de um indicador por localidade, prontos para colorir o mapa",
            description = "Sem 'ano', usa o mais recente. Devolve tambem o minimo e o maximo para a escala de cores.")
    public MapaDTO mapa(@PathVariable Integer indicador,
                        @RequestParam(required = false) Short ano,
                        @RequestParam(defaultValue = "uf") String nivel) {
        return mapa.mapa(indicador, ano, nivel);
    }
}
