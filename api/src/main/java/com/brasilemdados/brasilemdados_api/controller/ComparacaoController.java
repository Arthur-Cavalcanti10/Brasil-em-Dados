package com.brasilemdados.brasilemdados_api.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.brasilemdados.brasilemdados_api.dto.ComparacaoDTO;
import com.brasilemdados.brasilemdados_api.service.ComparacaoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@Tag(name = "Comparador")
public class ComparacaoController {

    private final ComparacaoService comparacao;

    public ComparacaoController(ComparacaoService comparacao) {
        this.comparacao = comparacao;
    }

    @GetMapping("/comparar")
    @Operation(summary = "Compara de 2 a 4 localidades em um indicador",
            description = "Exemplo: /comparar?ids=26,35&indicador=1")
    public ComparacaoDTO comparar(@RequestParam List<Integer> ids,
                                  @RequestParam Integer indicador) {
        return comparacao.comparar(ids, indicador);
    }
}
