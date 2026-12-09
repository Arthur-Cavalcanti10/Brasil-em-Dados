package com.brasilemdados.brasilemdados_api.dto;

import java.util.List;

/** maiores = do maior para o menor; menores = do menor para o maior. */
public record RankingDTO(IndicadorDTO indicador,
                         Short ano,
                         String nivel,
                         String regiao,
                         List<RankingItemDTO> maiores,
                         List<RankingItemDTO> menores)
{}
