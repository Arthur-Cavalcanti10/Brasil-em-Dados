package com.brasilemdados.brasilemdados_api.dto;

import java.math.BigDecimal;

public record RankingItemDTO(Integer posicao,
                             Integer idLocalidade,
                             String nome,
                             String ufSigla,
                             BigDecimal valor)
{}
