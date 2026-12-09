package com.brasilemdados.brasilemdados_api.dto;

public record IndicadorDTO(Integer id,
                           String codigo,
                           String nome,
                           String unidadeDeMedida,
                           String fonteIndicador,
                           String tabelaOrigem,
                           String variavelOrigem)
{}
