package com.brasilemdados.brasilemdados_api.service;

import java.util.List;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.brasilemdados.brasilemdados_api.dto.LocalidadeDTO;
import com.brasilemdados.brasilemdados_api.exception.RecursoNaoEncontradoException;
import com.brasilemdados.brasilemdados_api.mapper.Mapeador;
import com.brasilemdados.brasilemdados_api.model.Localidade;
import com.brasilemdados.brasilemdados_api.model.Regioes;
import com.brasilemdados.brasilemdados_api.model.Tipos;
import com.brasilemdados.brasilemdados_api.repository.LocalidadeRepository;

@Service
@Transactional(readOnly = true)
public class LocalidadeService {

    private final LocalidadeRepository localidades;

    public LocalidadeService(LocalidadeRepository localidades) {
        this.localidades = localidades;
    }

    @Cacheable("localidades")
    public List<LocalidadeDTO> listar(String nivel, String regiao) {
        Tipos tipo = Parametros.nivel(nivel);
        Regioes filtro = Parametros.regiao(regiao);
        return localidades.findByTipoOrderByNome(tipo).stream()
                .filter(l -> filtro == null || l.getRegiao() == filtro)
                .map(Mapeador::paraDTO)
                .toList();
    }

    public Localidade buscar(Integer id) {
        return localidades.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Localidade " + id + " nao encontrada."));
    }
}
