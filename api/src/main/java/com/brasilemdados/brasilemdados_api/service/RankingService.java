package com.brasilemdados.brasilemdados_api.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.brasilemdados.brasilemdados_api.dto.RankingDTO;
import com.brasilemdados.brasilemdados_api.dto.RankingItemDTO;
import com.brasilemdados.brasilemdados_api.mapper.Mapeador;
import com.brasilemdados.brasilemdados_api.model.Indicador;
import com.brasilemdados.brasilemdados_api.model.Regioes;
import com.brasilemdados.brasilemdados_api.model.Tipos;
import com.brasilemdados.brasilemdados_api.model.Valor;
import com.brasilemdados.brasilemdados_api.repository.ValorRepository;

@Service
@Transactional(readOnly = true)
public class RankingService {

    private final IndicadorService indicadores;
    private final ValorRepository valores;

    public RankingService(IndicadorService indicadores, ValorRepository valores) {
        this.indicadores = indicadores;
        this.valores = valores;
    }

    @Cacheable("ranking")
    public RankingDTO ranking(Integer idIndicador, Short ano, String nivel, String regiao, Integer limite) {
        Indicador indicador = indicadores.buscar(idIndicador);
        Tipos tipo = Parametros.nivel(nivel);
        Regioes filtro = Parametros.regiao(regiao);
        int lim = Parametros.limite(limite);
        Short anoRef = indicadores.anoOuUltimo(idIndicador, ano);

        // Ja vem ordenado do maior para o menor.
        List<Valor> lista = valores.findPorIndicadorAnoTipo(idIndicador, anoRef, tipo).stream()
                .filter(v -> filtro == null || v.getLocalidade().getRegiao() == filtro)
                .toList();

        int total = lista.size();
        int corte = Math.min(lim, total);

        List<RankingItemDTO> maiores = new ArrayList<>();
        for (int i = 0; i < corte; i++) {
            maiores.add(item(i + 1, lista.get(i)));
        }
        List<RankingItemDTO> menores = new ArrayList<>();
        for (int i = 0; i < corte; i++) {
            int indice = total - 1 - i;
            menores.add(item(indice + 1, lista.get(indice)));
        }

        return new RankingDTO(Mapeador.paraDTO(indicador), anoRef, tipo.name().toLowerCase(Locale.ROOT),
                filtro == null ? null : filtro.getRotulo(), maiores, menores);
    }

    private RankingItemDTO item(int posicao, Valor v) {
        return new RankingItemDTO(posicao, v.getLocalidade().getIdIbge(), v.getLocalidade().getNome(),
                v.getLocalidade().getUfSigla(), v.getValor());
    }
}
