package com.brasilemdados.brasilemdados_api.dto;

import java.util.List;

public record SerieIndicadorDTO(IndicadorDTO indicador, List<PontoDTO> pontos)
{}
