package com.brasilemdados.brasilemdados_api.dto;

import com.brasilemdados.brasilemdados_api.model.Indicador;
import com.brasilemdados.brasilemdados_api.model.Localidade;

public record ValorDTO (Localidade localidade,
                        Indicador indicador,
                        int ano,
                        double valor)
{}
