import { useState } from 'react'
import brasil from '@svg-maps/brazil'
import Estado from './Estado.jsx'
import JsonBox from './JsonBox.jsx'
import { paletaDe } from '../paletas.js'

const SEM_DADO = '#EEF1EC'

// Mapa do Brasil em SVG (geometria: @svg-maps/brazil, CC BY 4.0).
// O estado sob o mouse (ou com foco do teclado) e redesenhado numa camada por cima,
// que sobe e projeta sombra; o original fica no lugar, como a "base" do estado.
export default function Mapa({ estado, selecionado, aoSelecionar, formatar }) {
  const { data, erro, carregando } = estado
  const CORES = paletaDe(data?.indicador.codigo)
  const [sobre, setSobre] = useState(null)

  const porUf = new Map()
  const faixa = new Map()
  if (data) {
    data.itens.forEach((item) => porUf.set(item.ufSigla, item))
    // Faixas por posicao (quantis): uma escala linear deixaria quase tudo claro por causa de SP.
    const ordenados = [...data.itens].sort((a, b) => a.valor - b.valor)
    ordenados.forEach((item, i) => {
      faixa.set(item.ufSigla, Math.min(4, Math.floor((i * 5) / ordenados.length)))
    })
  }

  const estados = brasil.locations.map((l) => ({ ...l, uf: l.id.toUpperCase() }))
  const corDe = (uf) => (faixa.has(uf) ? CORES[faixa.get(uf)] : SEM_DADO)
  const itemSelecionado = data?.itens.find((i) => i.idLocalidade === selecionado)
  const ufSelecionada = itemSelecionado?.ufSigla ?? null
  const ufEmFoco = sobre ?? ufSelecionada
  const itemEmFoco = ufEmFoco ? porUf.get(ufEmFoco) : null
  const nomeEmFoco = estados.find((e) => e.uf === ufEmFoco)?.name

  return (
    <section className="cartao" aria-labelledby="titulo-mapa">
      <h2 id="titulo-mapa">
        Mapa por UF{data && <small> · {data.indicador.nome} ({data.ano})</small>}
      </h2>
      <Estado carregando={carregando} erro={erro} />
      <p className="mapa-info" aria-live="polite">
        {ufEmFoco ? (
          <>
            <strong>{nomeEmFoco}</strong>
            {itemEmFoco ? ` · ${formatar(itemEmFoco.valor)}` : ' · sem dado'}
          </>
        ) : (
          'Passe o mouse sobre um estado'
        )}
      </p>

      <svg
        className="mapa-brasil"
        viewBox={brasil.viewBox}
        role="group"
        aria-label="Mapa do Brasil por unidade da federação"
        onMouseLeave={() => setSobre(null)}
      >
        <g>
          {estados.map((e) => {
            const item = porUf.get(e.uf)
            const rotulo = item ? `${e.name}: ${formatar(item.valor)}` : e.name
            return (
              <path
                key={e.id}
                id={`uf-${e.id}`}
                d={e.path}
                className={e.uf === ufSelecionada ? 'uf selecionada' : 'uf'}
                style={{ fill: corDe(e.uf) }}
                tabIndex={0}
                role="button"
                aria-label={rotulo}
                aria-pressed={e.uf === ufSelecionada}
                onMouseEnter={() => setSobre(e.uf)}
                onFocus={() => setSobre(e.uf)}
                onBlur={() => setSobre(null)}
                onClick={() => item && aoSelecionar(item.idLocalidade)}
                onKeyDown={(ev) => {
                  if ((ev.key === 'Enter' || ev.key === ' ') && item) {
                    ev.preventDefault()
                    aoSelecionar(item.idLocalidade)
                  }
                }}
              />
            )
          })}
        </g>
        {/* Camada de elevacao: nao captura o mouse, so desenha a copia que sobe. */}
        {ufSelecionada && ufSelecionada !== sobre && (
          <use key={`sel-${ufSelecionada}`} href={`#uf-${ufSelecionada.toLowerCase()}`} className="uf-elevado fixo" />
        )}
        {sobre && <use key={`hov-${sobre}`} href={`#uf-${sobre.toLowerCase()}`} className="uf-elevado" />}
      </svg>

      {data && (
        <>
          <div className="legenda">
            {CORES.map((cor) => (
              <span key={cor} style={{ background: cor }} />
            ))}
          </div>
          <p className="legenda-texto">
            <span>Menor: {formatar(data.minimo)}</span>
            <span>Maior: {formatar(data.maximo)}</span>
          </p>
          <p className="fonte">
            {data.indicador.fonte} · {data.ano} · Mapa: @svg-maps/brazil (CC BY 4.0)
          </p>
          <JsonBox dados={data} />
        </>
      )}
    </section>
  )
}
