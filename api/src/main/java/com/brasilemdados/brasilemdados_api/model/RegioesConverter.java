package com.brasilemdados.brasilemdados_api.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/** Converte entre o enum Regioes e o texto gravado no banco ("Nordeste", "Centro-Oeste"...). */
@Converter
public class RegioesConverter implements AttributeConverter<Regioes, String> {

    @Override
    public String convertToDatabaseColumn(Regioes regiao) {
        return regiao == null ? null : regiao.getRotulo();
    }

    @Override
    public Regioes convertToEntityAttribute(String texto) {
        return texto == null ? null : Regioes.deRotulo(texto);
    }
}
