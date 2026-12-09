package com.brasilemdados.brasilemdados_api.dto;

public record IndicadorDTO(Integer id,
                           String codigo,
                           String nome,
                           String unidade,
                           String fonte,
                           String tabelaOrigem,
                           String variavelOrigem)
{}
