package com.brasilemdados.brasilemdados_api.mapper;

import com.brasilemdados.brasilemdados_api.dto.IndicadorDTO;
import com.brasilemdados.brasilemdados_api.dto.LocalidadeDTO;
import com.brasilemdados.brasilemdados_api.model.Indicador;
import com.brasilemdados.brasilemdados_api.model.Localidade;

/** Converte entidades JPA em DTOs. Nenhuma entidade sai direto pela API. */
public final class Mapeador {

    private Mapeador() {
    }

    public static IndicadorDTO paraDTO(Indicador i) {
        return new IndicadorDTO(i.getId(), i.getCodigo(), i.getNome(), i.getUnidadeDeMedida(),
                i.getFonteIndicador(), i.getTabelaOrigem(), i.getVariavelOrigem());
    }

    public static LocalidadeDTO paraDTO(Localidade l) {
        return new LocalidadeDTO(l.getIdIbge(), l.getNome(), l.getTipo(), l.getUfSigla(),
                l.getIdUf(), l.getRegiao());
    }
}
