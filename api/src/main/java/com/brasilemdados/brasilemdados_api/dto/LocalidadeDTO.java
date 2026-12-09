package com.brasilemdados.brasilemdados_api.dto;

import com.brasilemdados.brasilemdados_api.model.Regioes;
import com.brasilemdados.brasilemdados_api.model.Tipos;

public record LocalidadeDTO(Integer idIbge,
                            String nome,
                            Tipos tipo,
                            String ufSigla,
                            Integer idUf,
                            Regioes regiao)
{}
