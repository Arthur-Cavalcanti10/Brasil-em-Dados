package com.brasilemdados.brasilemdados_api.dto;

import jakarta.validation.constraints.NotBlank;

public record IndicadorDTO (Long id,
                            String nome,
                            String unidadeDeMedida,
                            String fonteIndicador,
                            String tabelaOrigem)
{}
