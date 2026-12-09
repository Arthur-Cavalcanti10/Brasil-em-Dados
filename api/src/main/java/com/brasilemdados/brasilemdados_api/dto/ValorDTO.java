package com.brasilemdados.brasilemdados_api.dto;

import java.math.BigDecimal;

/** Leva so os ids das entidades, para nao expor objetos JPA (e evitar LazyInitializationException). */
public record ValorDTO(Integer idLocalidade,
                       Integer idIndicador,
                       Short ano,
                       BigDecimal valor)
{}
