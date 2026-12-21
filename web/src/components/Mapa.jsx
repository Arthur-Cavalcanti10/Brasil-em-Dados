import { useEffect, useLayoutEffect, useRef, useState } from 'react'
import brasil from '@svg-maps/brazil'
import Estado from './Estado.jsx'
import JsonBox from './JsonBox.jsx'
import { paletaDe } from '../paletas.js'

const SEM_DADO = '#EEF1EC'
const [X0, Y0, LARG, ALT] = brasil.viewBox.split(' ').map(Number)
const TOTAL = [X0, Y0, LARG, ALT]
const reduzido = () => window.matchMedia?.('(prefers-reduced-motion: reduce)').matches
const suave = (t) => (t < 0.5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2)

// Enquadramento de um estado: caixa dele com folga, na mesma proporcao do mapa inteiro.
function enquadrar(caixa) {
  const folga = 1.25
  let w = caixa.width * folga
  let h = caixa.height * folga
  if (w / h > LARG / ALT) h = (w * ALT) / LARG
  else w = (h * LARG) / ALT
  return [caixa.x + caixa.width / 2 - w / 2, caixa.y + caixa.height / 2 - h / 2, w, h]
}

// Mapa do Brasil em SVG (geometria: @svg-maps/brazil, CC BY 4.0).
// O estado sob o mouse (ou com foco do teclado) e redesenhado numa camada por cima,
// que sobe e projeta sombra; o original fica no lugar, como a "base" do estado.
export default function Mapa({ estado, selecionado, aoSelecionar, formatar, aoVoltar }) {
  const { data, erro, carregando } = estado
  const CORES = paletaDe(data?.indicador.codigo)
  const [sobre, setSobre] = useState(null)
  const [vb, setVb] = useState(TOTAL)
  const vbAtual = useRef(TOTAL)
  const svgRef = useRef(null)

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
  const detalhe = Boolean(ufSelecionada)

  // Zoom: anima o viewBox ate o estado escolhido (ou de volta ao Brasil inteiro).
  useLayoutEffect(() => {
    const el = ufSelecionada && svgRef.current?.querySelector(`#uf-${ufSelecionada.toLowerCase()}`)
    const alvo = el ? enquadrar(el.getBBox()) : TOTAL
    const origem = vbAtual.current
    if (reduzido()) {
      vbAtual.current = alvo
      setVb(alvo)
      return undefined
    }
    let quadro
    const inicio = performance.now()
    const passo = (agora) => {
      const t = suave(Math.min(1, (agora - inicio) / 800))
      const atual = origem.map((v, i) => v + (alvo[i] - v) * t)
      vbAtual.current = atual
      setVb(atual)
      if (t < 1) quadro = requestAnimationFrame(passo)
    }
    quadro = requestAnimationFrame(passo)
    return () => cancelAnimationFrame(quadro)
  }, [ufSelecionada])

  // Esc volta ao Brasil.
  useEffect(() => {
    if (!detalhe) return undefined
    const aoTeclar = (ev) => ev.key === 'Escape' && aoVoltar?.()
    window.addEventListener('keydown', aoTeclar)
    return () => window.removeEventListener('keydown', aoTeclar)
  }, [detalhe, aoVoltar])

  return (
    <section className="cartao" aria-labelledby="titulo-mapa">
      <div className="cabecalho-cartao">
        <h2 id="titulo-mapa">
          {detalhe ? nomeEmFoco : 'Mapa por UF'}
          {data && <small> · {data.indicador.nome} ({data.ano})</small>}
        </h2>
        {detalhe && (
          <button type="button" className="voltar" onClick={aoVoltar}>
            ← Voltar ao Brasil
          </button>
        )}
      </div>
      <Estado carregando={carregando} erro={erro} />
      <p className={detalhe ? 'mapa-info oculto' : 'mapa-info'} aria-live="polite">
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
        ref={svgRef}
        className={detalhe ? 'mapa-brasil zoom' : 'mapa-brasil'}
        viewBox={vb.join(' ')}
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
        {!detalhe && ufSelecionada && ufSelecionada !== sobre && (
          <use key={`sel-${ufSelecionada}`} href={`#uf-${ufSelecionada.toLowerCase()}`} className="uf-elevado fixo" />
        )}
        {!detalhe && sobre && <use key={`hov-${sobre}`} href={`#uf-${sobre.toLowerCase()}`} className="uf-elevado" />}
      </svg>

      {data && !detalhe && (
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
