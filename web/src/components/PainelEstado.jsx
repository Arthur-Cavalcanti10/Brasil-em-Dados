import { useEffect, useRef, useState } from 'react'
import { perfil } from '../api.js'
import { formatarValor } from '../format.js'
import { useApi } from '../hooks/useApi.js'
import { useContagem } from '../hooks/useContagem.js'
import { resumoBrasil } from '../brasil.js'
import { paletaDe } from '../paletas.js'
import { abasDisponiveis } from '../temas.js'
import Estado from './Estado.jsx'

function Metrica({ serie, indice, ativo, brasil }) {
  const ultimo = serie.pontos[serie.pontos.length - 1]
  const animado = useContagem(ultimo ? Number(ultimo.valor) : null)
  const cor = paletaDe(serie.indicador.codigo)[3]
  const unidade = serie.indicador.unidade
  return (
    <div className={ativo ? 'metrica-estado ativa' : 'metrica-estado'} style={{ '--i': indice, '--cor': cor }}>
      <span className="rotulo">{serie.indicador.nome}</span>
      <strong className="numero">{ultimo ? formatarValor(animado, unidade) : 'sem dado'}</strong>
      <span className="fonte">
        {ultimo ? `${ultimo.ano} · ` : ''}
        {serie.indicador.fonte}
      </span>
      {brasil && <span className="comparativo">Brasil: {formatarValor(brasil, unidade)}</span>}
    </div>
  )
}

// Painel fixo ao lado do mapa: mostra o Brasil e, ao clicar num estado, as metricas dele.
// O conteudo troca no meio da animacao da peca, com uma saida e uma entrada curtas.
export default function PainelEstado({ selecionado, indicadorAtivo, mapasBrasil }) {
  const [exibido, setExibido] = useState(selecionado)
  const [saindo, setSaindo] = useState(false)
  const cache = useRef(new Map())
  const [, atualizar] = useState(0)

  const { data, erro, carregando } = useApi(selecionado ? () => perfil(selecionado) : null, [selecionado])
  useEffect(() => {
    if (data && selecionado) {
      cache.current.set(selecionado, data)
      atualizar((n) => n + 1)
    }
  }, [data, selecionado])

  useEffect(() => {
    if (selecionado === exibido) return undefined
    setSaindo(true)
    const t = setTimeout(() => {
      setExibido(selecionado)
      setSaindo(false)
    }, 900)
    return () => clearTimeout(t)
  }, [selecionado, exibido])

  const brasil = mapasBrasil ? resumoBrasil(mapasBrasil) : null
  const perfilExibido = exibido ? cache.current.get(exibido) : null
  const series = exibido ? perfilExibido?.indicadores : brasil
  const valorBrasil = Object.fromEntries((brasil ?? []).map((s) => [s.indicador.id, s.pontos[0]?.valor]))

  let indice = 0
  const grupos = series
    ? abasDisponiveis(series.map((s) => s.indicador)).map((aba) => ({
        aba,
        series: aba.indicadores.map((i) => series.find((s) => s.indicador.id === i.id)),
      }))
    : []
  const aproximado = !exibido && brasil?.some((s) => s.aproximado)

  return (
    <section className="cartao painel-estado" aria-labelledby="titulo-estado" aria-live="polite">
      {exibido && !perfilExibido && <Estado carregando={carregando} erro={erro} />}
      {!exibido && !brasil && <Estado carregando erro={null} />}
      {series && (
        <div className={saindo ? 'painel-conteudo saindo' : 'painel-conteudo'} key={exibido ?? 'brasil'}>
          <header className="painel-cabecalho" style={{ '--i': 0 }}>
            <h2 id="titulo-estado">{exibido ? perfilExibido.localidade.nome : 'Brasil'}</h2>
            <p>
              {exibido
                ? `${perfilExibido.localidade.ufSigla} · Região ${perfilExibido.localidade.regiao}`
                : 'Visão geral dos 27 estados · clique num estado para ver os dados dele'}
            </p>
          </header>
          <div className="grupos-estado">
            {grupos.map(({ aba, series: lista }) => (
              <div className="grupo-estado" key={aba.id}>
                <h3 style={{ '--i': ++indice }}>{aba.nome}</h3>
                <div className="metricas-estado">
                  {lista.map((serie) => (
                    <Metrica
                      key={serie.indicador.id}
                      serie={serie}
                      indice={++indice}
                      ativo={serie.indicador.id === indicadorAtivo}
                      brasil={exibido ? valorBrasil[serie.indicador.id] : null}
                    />
                  ))}
                </div>
              </div>
            ))}
          </div>
          {aproximado && (
            <p className="fonte nota">
              População, área e densidade do Brasil são somas dos estados. As taxas são a média dos estados
              ponderada pela população (aproximação).
            </p>
          )}
        </div>
      )}
    </section>
  )
}
