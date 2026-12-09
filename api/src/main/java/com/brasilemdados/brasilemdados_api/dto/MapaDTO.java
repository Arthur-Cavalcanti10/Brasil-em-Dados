package com.brasilemdados.brasilemdados_api.dto;

import java.math.BigDecimal;
import java.util.List;

/** minimo e maximo ja vem calculados para o front montar a escala de cores. */
public record MapaDTO(IndicadorDTO indicador,
                      Short ano,
                      String nivel,
                      BigDecimal minimo,
                      BigDecimal maximo,
                      List<MapaItemDTO> itens)
{}
