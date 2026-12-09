package com.brasilemdados.brasilemdados_api.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.brasilemdados.brasilemdados_api.model.Localidade;
import com.brasilemdados.brasilemdados_api.model.Tipos;

public interface LocalidadeRepository extends JpaRepository<Localidade, Integer> {

    List<Localidade> findByTipoOrderByNome(Tipos tipo);
}
