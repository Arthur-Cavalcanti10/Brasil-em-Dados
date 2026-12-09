package com.brasilemdados.brasilemdados_api.service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.brasilemdados.brasilemdados_api.dto.MapaDTO;
import com.brasilemdados.brasilemdados_api.dto.MapaItemDTO;
import com.brasilemdados.brasilemdados_api.mapper.Mapeador;
import com.brasilemdados.brasilemdados_api.model.Indicador;
import com.brasilemdados.brasilemdados_api.model.Tipos;
import com.brasilemdados.brasilemdados_api.repository.ValorRepository;

@Service
@Transactional(readOnly = true)
public class MapaService {

    private final IndicadorService indicadores;
    private final ValorRepository valores;

    public MapaService(IndicadorService indicadores, ValorRepository valores) {
        this.indicadores = indicadores;
        this.valores = valores;
    }

    @Cacheable("mapa")
    public MapaDTO mapa(Integer idIndicador, Short ano, String nivel) {
        Indicador indicador = indicadores.buscar(idIndicador);
        Tipos tipo = Parametros.nivel(nivel);
        Short anoRef = indicadores.anoOuUltimo(idIndicador, ano);

        List<MapaItemDTO> itens = valores.findPorIndicadorAnoTipo(idIndicador, anoRef, tipo).stream()
                .map(v -> new MapaItemDTO(v.getLocalidade().getIdIbge(), v.getLocalidade().getNome(),
                        v.getLocalidade().getUfSigla(), v.getValor()))
                .toList();

        BigDecimal minimo = itens.stream().map(MapaItemDTO::valor).min(Comparator.naturalOrder()).orElse(null);
        BigDecimal maximo = itens.stream().map(MapaItemDTO::valor).max(Comparator.naturalOrder()).orElse(null);

        return new MapaDTO(Mapeador.paraDTO(indicador), anoRef, tipo.name().toLowerCase(Locale.ROOT),
                minimo, maximo, itens);
    }
}
