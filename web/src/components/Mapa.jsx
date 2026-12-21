import { useEffect, useLayoutEffect, useRef, useState } from 'react'
import brasil from '@svg-maps/brazil'
import Estado from './Estado.jsx'
import { paletaDe } from '../paletas.js'

const SEM_DADO = '#EEF1EC'
const [X0, Y0, LARG, ALT] = brasil.viewBox.split(' ').map(Number)
const lim = (x) => Math.min(1, Math.max(0, x))
const suave = (t) => (t < 0.5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2)
const saida = (t) => 1 - Math.pow(1 - t, 3)

// A animacao e uma unica linha do tempo `tau` (0 = peca no lugar, 1 = peca grande no centro).
// Na saida ela corre de 0 a 1; na volta, de 1 a 0 (o mesmo caminho, de tras para frente).
// Tres fases se sobrepoem:
//   levanta: a peca sobe do mapa (sombra e espessura aparecem) antes de sair do lugar;
//   viagem: ela segue um arco ate o centro, crescendo e girando um pouco;
//   pais: o Brasil inteiro desliza para a esquerda, ja com a peca solta.
function fases(tau) {
  return {
    levanta: saida(lim(tau / 0.22)),
    viagem: suave(lim((tau - 0.14) / 0.86)),
    pais: suave(lim((tau - 0.22) / 0.78)),
  }
}

function deslocamentoPais(tau) {
  return fases(tau).pais * LARG * 1.45
}

function transformar(caixa, tau) {
  const { levanta, viagem } = fases(tau)
  const cx = caixa.x + caixa.width / 2
  const cy = caixa.y + caixa.height / 2
  const alvo = Math.min((LARG * 0.86) / caixa.width, (ALT * 0.86) / caixa.height)
  const escala = (1 + (alvo - 1) * viagem) * (1 + 0.07 * levanta)
  const arco = Math.sin(Math.PI * viagem)
  const dx = X0 + LARG / 2 - cx
  const x = cx + dx * viagem
  const y = cy + (Y0 + ALT / 2 - cy) * viagem - ALT * 0.09 * arco - 5 * levanta
  const giro = (dx >= 0 ? 1 : -1) * 8 * arco
  return `translate(${x} ${y}) rotate(${giro}) scale(${escala}) translate(${-cx} ${-cy})`
}

// O estado solto, com volume: camadas empilhadas formam a espessura, uma luz suave
// brilha na face de cima e a sombra cresce com a altura.
const CAMADAS = 10
function Peca({ peca, caminho, cor }) {
  const { levanta } = fases(peca.e)
  const passo = 0.25 + 0.35 * levanta
  return (
    <g
      className="peca"
      transform={transformar(peca.caixa, peca.e)}
      style={{ filter: `drop-shadow(0 ${16 * levanta}px ${14 * levanta}px rgba(20,33,28,.38))` }}
    >
      {Array.from({ length: CAMADAS }, (_, k) => (
        <path
          key={k}
          d={caminho}
          className="peca-lado"
          style={{ fill: `color-mix(in srgb, ${cor} 52%, #14211c)` }}
          transform={`translate(0 ${(CAMADAS - k) * passo})`}
        />
      ))}
      <path d={caminho} className="peca-forma" style={{ fill: cor }} />
      <path d={caminho} className="peca-brilho" />
    </g>
  )
}

export default function Mapa({ estado, selecionado, aoSelecionar, formatar, aoVoltar }) {
  const { data, erro, carregando } = estado
  const CORES = paletaDe(data?.indicador.codigo)
  const [sobre, setSobre] = useState(null)
  const [peca, setPeca] = useState(null) // { uf, caixa, e }: o estado solto do mapa
  const eAtual = useRef(0)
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

  // Peca de quebra-cabeca: o estado se solta do mapa, cresce ate o centro e, na volta, encaixa de novo.
  useLayoutEffect(() => {
    const subindo = Boolean(ufSelecionada)
    let uf = ufSelecionada
    let caixa
    if (subindo) {
      caixa = svgRef.current?.querySelector(`#uf-${uf.toLowerCase()}`)?.getBBox()
    } else if (peca) {
      uf = peca.uf
      caixa = peca.caixa
    }
    if (!caixa) return undefined
    const origem = eAtual.current
    let quadro
    const inicio = performance.now()
    const duracao = (subindo ? 2600 : 2200) * (subindo ? 1 - origem : origem || 1) + 1
    const passo = (agora) => {
      const t = Math.min(1, (agora - inicio) / duracao)
      const e = subindo ? origem + (1 - origem) * t : origem * (1 - t)
      eAtual.current = e
      if (!subindo && t >= 1) setPeca(null)
      else setPeca({ uf, caixa, e })
      if (t < 1) quadro = requestAnimationFrame(passo)
    }
    quadro = requestAnimationFrame(passo)
    return () => cancelAnimationFrame(quadro)
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [ufSelecionada])

  // Esc volta ao Brasil.
  useEffect(() => {
    if (!detalhe) return undefined
    const aoTeclar = (ev) => ev.key === 'Escape' && aoVoltar?.()
    window.addEventListener('keydown', aoTeclar)
    return () => window.removeEventListener('keydown', aoTeclar)
  }, [detalhe, aoVoltar])

  return (
    <section className="cartao palco" aria-labelledby="titulo-mapa">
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
            <span>{itemEmFoco ? formatar(itemEmFoco.valor) : 'sem dado'}</span>
          </>
        ) : (
          'Passe o mouse sobre um estado e clique para soltá-lo do mapa'
        )}
      </p>

      <svg
        ref={svgRef}
        className={detalhe || peca ? 'mapa-brasil zoom' : 'mapa-brasil'}
        viewBox={brasil.viewBox}
        role="group"
        aria-label="Mapa do Brasil por unidade da federação"
        onMouseLeave={() => setSobre(null)}
      >
        <defs>
          <linearGradient id="brilho-peca" x1="0" y1="0" x2="1" y2="1">
            <stop offset="0" stopColor="#fff" stopOpacity=".42" />
            <stop offset=".55" stopColor="#fff" stopOpacity="0" />
            <stop offset="1" stopColor="#000" stopOpacity=".18" />
          </linearGradient>
        </defs>
        <g transform={`translate(${peca ? -deslocamentoPais(peca.e) : 0} 0)`}>
        <g>
          {estados.map((e) => {
            const item = porUf.get(e.uf)
            const rotulo = item ? `${e.name}: ${formatar(item.valor)}` : e.name
            return (
              <path
                key={e.id}
                id={`uf-${e.id}`}
                d={e.path}
                className={e.uf === (ufSelecionada ?? peca?.uf) ? 'uf selecionada' : 'uf'}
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
        </g>
        {peca && <Peca peca={peca} caminho={estados.find((e) => e.uf === peca.uf).path} cor={corDe(peca.uf)} />}
      </svg>

      {data && (
        <div className={detalhe ? 'rodape-mapa apagado' : 'rodape-mapa'}>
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
        </div>
      )}
    </section>
  )
}
