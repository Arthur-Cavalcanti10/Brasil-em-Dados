package com.brasilemdados.brasilemdados_api.dto;

import java.math.BigDecimal;

public record MapaItemDTO(Integer idLocalidade,
                          String nome,
                          String ufSigla,
                          BigDecimal valor)
{}
