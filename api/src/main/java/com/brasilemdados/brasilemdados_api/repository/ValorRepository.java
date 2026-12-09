package com.brasilemdados.brasilemdados_api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.brasilemdados.brasilemdados_api.model.Tipos;
import com.brasilemdados.brasilemdados_api.model.Valor;
import com.brasilemdados.brasilemdados_api.model.ValorId;

public interface ValorRepository extends JpaRepository<Valor, ValorId> {

    /** Ano mais recente com dados para o indicador (vazio se ainda nao ha carga). */
    @Query("select max(v.ano) from Valor v where v.indicador.id = :idIndicador")
    Optional<Short> findUltimoAno(@Param("idIndicador") Integer idIndicador);

    /** Todos os valores de um indicador/ano/nivel, do maior para o menor. Base do ranking e do mapa. */
    @Query("select v from Valor v join fetch v.localidade l "
            + "where v.indicador.id = :idIndicador and v.ano = :ano and l.tipo = :tipo "
            + "order by v.valor desc, l.nome asc")
    List<Valor> findPorIndicadorAnoTipo(@Param("idIndicador") Integer idIndicador,
                                        @Param("ano") Short ano,
                                        @Param("tipo") Tipos tipo);

    /** Todos os indicadores de uma localidade, ao longo dos anos. */
    @Query("select v from Valor v join fetch v.indicador i "
            + "where v.localidade.idIbge = :idLocalidade "
            + "order by i.id, v.ano")
    List<Valor> findPerfil(@Param("idLocalidade") Integer idLocalidade);

    /** Um indicador, varias localidades, ao longo dos anos. */
    @Query("select v from Valor v join fetch v.localidade l "
            + "where v.indicador.id = :idIndicador and l.idIbge in :ids "
            + "order by v.ano")
    List<Valor> findComparacao(@Param("idIndicador") Integer idIndicador,
                               @Param("ids") List<Integer> ids);
}
