import { perfil } from '../api.js'
import { formatarValor } from '../format.js'
import { useApi } from '../hooks/useApi.js'
import { useContagem } from '../hooks/useContagem.js'
import { paletaDe } from '../paletas.js'
import { abasDisponiveis } from '../temas.js'
import Estado from './Estado.jsx'

function Metrica({ serie, indice, ativo }) {
  const ultimo = serie.pontos[serie.pontos.length - 1]
  const animado = useContagem(ultimo ? Number(ultimo.valor) : null)
  const cor = paletaDe(serie.indicador.codigo)[3]
  return (
    <div className={ativo ? 'metrica-estado ativa' : 'metrica-estado'} style={{ '--i': indice, '--cor': cor }}>
      <span className="rotulo">{serie.indicador.nome}</span>
      <strong className="numero">{ultimo ? formatarValor(animado, serie.indicador.unidade) : 'sem dado'}</strong>
      <span className="fonte">
        {ultimo ? `${ultimo.ano} · ` : ''}
        {serie.indicador.fonte}
      </span>
    </div>
  )
}

// Painel que entra ao lado do estado ampliado: todas as metricas dele, agrupadas por assunto.
export default function PainelEstado({ idLocalidade, indicadorAtivo }) {
  const { data, erro, carregando } = useApi(() => perfil(idLocalidade), [idLocalidade])

  let indice = 0
  const grupos = data
    ? abasDisponiveis(data.indicadores.map((s) => s.indicador)).map((aba) => ({
        aba,
        series: aba.indicadores.map((i) => data.indicadores.find((s) => s.indicador.id === i.id)),
      }))
    : []

  return (
    <section className="cartao painel-estado" aria-labelledby="titulo-estado">
      <Estado carregando={carregando} erro={erro} />
      {data && (
        <>
          <header className="painel-cabecalho" style={{ '--i': 0 }}>
            <h2 id="titulo-estado">{data.localidade.nome}</h2>
            <p>
              {data.localidade.ufSigla} · Região {data.localidade.regiao}
            </p>
          </header>
          <div className="grupos-estado">
          {grupos.map(({ aba, series }) => (
            <div className="grupo-estado" key={aba.id}>
              <h3 style={{ '--i': ++indice }}>{aba.nome}</h3>
              <div className="metricas-estado">
                {series.map((serie) => (
                  <Metrica
                    key={serie.indicador.id}
                    serie={serie}
                    indice={++indice}
                    ativo={serie.indicador.id === indicadorAtivo}
                  />
                ))}
              </div>
            </div>
          ))}
          </div>
        </>
      )}
    </section>
  )
}
