package com.brasilemdados.brasilemdados_api.dto;

import java.util.List;

public record ComparacaoDTO(IndicadorDTO indicador, List<SerieLocalidadeDTO> series)
{}
