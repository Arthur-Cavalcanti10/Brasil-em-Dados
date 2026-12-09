package com.brasilemdados.brasilemdados_api.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.brasilemdados.brasilemdados_api.dto.ComparacaoDTO;
import com.brasilemdados.brasilemdados_api.dto.PontoDTO;
import com.brasilemdados.brasilemdados_api.dto.SerieLocalidadeDTO;
import com.brasilemdados.brasilemdados_api.exception.ParametroInvalidoException;
import com.brasilemdados.brasilemdados_api.mapper.Mapeador;
import com.brasilemdados.brasilemdados_api.model.Indicador;
import com.brasilemdados.brasilemdados_api.model.Localidade;
import com.brasilemdados.brasilemdados_api.model.Valor;
import com.brasilemdados.brasilemdados_api.repository.ValorRepository;

@Service
@Transactional(readOnly = true)
public class ComparacaoService {

    private static final int MINIMO = 2;
    private static final int MAXIMO = 4;

    private final IndicadorService indicadores;
    private final LocalidadeService localidades;
    private final ValorRepository valores;

    public ComparacaoService(IndicadorService indicadores, LocalidadeService localidades, ValorRepository valores) {
        this.indicadores = indicadores;
        this.localidades = localidades;
        this.valores = valores;
    }

    @Cacheable("comparacao")
    public ComparacaoDTO comparar(List<Integer> ids, Integer idIndicador) {
        List<Integer> unicos = ids == null ? List.of() : ids.stream().distinct().toList();
        if (unicos.size() < MINIMO || unicos.size() > MAXIMO) {
            throw new ParametroInvalidoException(
                    "Informe de " + MINIMO + " a " + MAXIMO + " localidades diferentes em 'ids'.");
        }
        Indicador indicador = indicadores.buscar(idIndicador);

        Map<Integer, List<PontoDTO>> pontos = new HashMap<>();
        for (Valor v : valores.findComparacao(idIndicador, unicos)) {
            pontos.computeIfAbsent(v.getLocalidade().getIdIbge(), k -> new ArrayList<>())
                    .add(new PontoDTO(v.getAno(), v.getValor()));
        }

        // Mantem a ordem em que as localidades foram pedidas; 404 se alguma nao existir.
        List<SerieLocalidadeDTO> series = new ArrayList<>();
        for (Integer id : unicos) {
            Localidade localidade = localidades.buscar(id);
            series.add(new SerieLocalidadeDTO(Mapeador.paraDTO(localidade), pontos.getOrDefault(id, List.of())));
        }
        return new ComparacaoDTO(Mapeador.paraDTO(indicador), series);
    }
}
