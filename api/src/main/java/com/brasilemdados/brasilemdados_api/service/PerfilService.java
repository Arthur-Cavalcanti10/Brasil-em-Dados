package com.brasilemdados.brasilemdados_api.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.brasilemdados.brasilemdados_api.dto.PerfilDTO;
import com.brasilemdados.brasilemdados_api.dto.PontoDTO;
import com.brasilemdados.brasilemdados_api.dto.SerieIndicadorDTO;
import com.brasilemdados.brasilemdados_api.mapper.Mapeador;
import com.brasilemdados.brasilemdados_api.model.Localidade;
import com.brasilemdados.brasilemdados_api.model.Valor;
import com.brasilemdados.brasilemdados_api.repository.ValorRepository;

@Service
@Transactional(readOnly = true)
public class PerfilService {

    private final LocalidadeService localidades;
    private final ValorRepository valores;

    public PerfilService(LocalidadeService localidades, ValorRepository valores) {
        this.localidades = localidades;
        this.valores = valores;
    }

    @Cacheable("perfil")
    public PerfilDTO perfil(Integer idLocalidade) {
        Localidade localidade = localidades.buscar(idLocalidade);

        // Agrupa por indicador mantendo a ordem (a consulta ja vem ordenada por indicador e ano).
        Map<Integer, List<Valor>> porIndicador = new LinkedHashMap<>();
        for (Valor v : valores.findPerfil(idLocalidade)) {
            porIndicador.computeIfAbsent(v.getIndicador().getId(), k -> new ArrayList<>()).add(v);
        }

        List<SerieIndicadorDTO> series = porIndicador.values().stream()
                .map(lista -> new SerieIndicadorDTO(
                        Mapeador.paraDTO(lista.get(0).getIndicador()),
                        lista.stream().map(v -> new PontoDTO(v.getAno(), v.getValor()))
                                .toList()))
                .toList();

        return new PerfilDTO(Mapeador.paraDTO(localidade), series);
    }
}
