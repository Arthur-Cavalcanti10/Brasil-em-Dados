package com.brasilemdados.brasilemdados_api.dto;

import com.brasilemdados.brasilemdados_api.model.Regioes;
import com.brasilemdados.brasilemdados_api.model.Tipos;

public record LocalidadeDTO (Long idIbge,
                             String nome,
                             Tipos tipo,
                             String ufSigla,
                             Long idUf,
                             Regioes Regiao)
{}
