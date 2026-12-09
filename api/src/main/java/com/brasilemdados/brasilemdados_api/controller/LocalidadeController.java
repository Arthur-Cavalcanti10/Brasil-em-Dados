package com.brasilemdados.brasilemdados_api.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.brasilemdados.brasilemdados_api.dto.LocalidadeDTO;
import com.brasilemdados.brasilemdados_api.dto.PerfilDTO;
import com.brasilemdados.brasilemdados_api.service.LocalidadeService;
import com.brasilemdados.brasilemdados_api.service.PerfilService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/localidades")
@Tag(name = "Localidades")
public class LocalidadeController {

    private final LocalidadeService localidades;
    private final PerfilService perfis;

    public LocalidadeController(LocalidadeService localidades, PerfilService perfis) {
        this.localidades = localidades;
        this.perfis = perfis;
    }

    @GetMapping
    @Operation(summary = "Lista estados (ou municipios), com filtro opcional de regiao")
    public List<LocalidadeDTO> listar(@RequestParam(defaultValue = "uf") String nivel,
                                      @RequestParam(required = false) String regiao) {
        return localidades.listar(nivel, regiao);
    }

    @GetMapping("/{id}/perfil")
    @Operation(summary = "Todos os indicadores de uma localidade, ao longo dos anos")
    public PerfilDTO perfil(@PathVariable Integer id) {
        return perfis.perfil(id);
    }
}
