package com.brasilemdados.brasilemdados_api.service;

import java.util.List;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.brasilemdados.brasilemdados_api.dto.IndicadorDTO;
import com.brasilemdados.brasilemdados_api.exception.RecursoNaoEncontradoException;
import com.brasilemdados.brasilemdados_api.mapper.Mapeador;
import com.brasilemdados.brasilemdados_api.model.Indicador;
import com.brasilemdados.brasilemdados_api.repository.IndicadorRepository;
import com.brasilemdados.brasilemdados_api.repository.ValorRepository;

@Service
@Transactional(readOnly = true)
public class IndicadorService {

    private final IndicadorRepository indicadores;
    private final ValorRepository valores;

    public IndicadorService(IndicadorRepository indicadores, ValorRepository valores) {
        this.indicadores = indicadores;
        this.valores = valores;
    }

    @Cacheable("indicadores")
    public List<IndicadorDTO> listar() {
        return indicadores.findAll(Sort.by("id")).stream().map(Mapeador::paraDTO).toList();
    }

    public Indicador buscar(Integer id) {
        return indicadores.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Indicador " + id + " nao encontrado."));
    }

    /** Usa o ano pedido ou, se vier vazio, o mais recente com dados. */
    public Short anoOuUltimo(Integer idIndicador, Short ano) {
        if (ano != null) {
            return ano;
        }
        return valores.findUltimoAno(idIndicador)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "O indicador " + idIndicador + " ainda nao tem valores carregados."));
    }
}
