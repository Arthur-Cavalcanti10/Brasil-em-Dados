import Estado from './Estado.jsx'
import JsonBox from './JsonBox.jsx'

// Posicao (coluna, linha) de cada UF no mapa de quadrados.
const POSICAO = {
  RR: [2, 0], AP: [4, 0],
  AM: [1, 1], PA: [3, 1], MA: [4, 1], CE: [5, 1], RN: [6, 1],
  AC: [0, 2], RO: [1, 2], MT: [2, 2], TO: [3, 2], PI: [4, 2], PE: [5, 2], PB: [6, 2],
  MS: [2, 3], GO: [3, 3], BA: [4, 3], AL: [5, 3], SE: [6, 3],
  DF: [3, 4], MG: [4, 4], ES: [5, 4],
  PR: [2, 5], SP: [3, 5], RJ: [4, 5],
  SC: [2, 6], RS: [2, 7],
}
const CORES = ['#E6F2EC', '#B7DCCB', '#6FB99B', '#2A7F63', '#0B5D45']
const TEXTO = ['#14211C', '#14211C', '#14211C', '#FFFFFF', '#FFFFFF']

export default function Mapa({ estado, selecionado, aoSelecionar, formatar }) {
  const { data, erro, carregando } = estado

  // Cor por posicao no ranking (5 faixas): uma escala linear deixaria quase tudo claro por causa de SP.
  const faixa = new Map()
  if (data) {
    const ordenados = [...data.itens].sort((a, b) => a.valor - b.valor)
    ordenados.forEach((item, i) => {
      faixa.set(item.idLocalidade, Math.min(4, Math.floor((i * 5) / ordenados.length)))
    })
  }

  return (
    <section className="cartao" aria-labelledby="titulo-mapa">
      <h2 id="titulo-mapa">Mapa por UF</h2>
      <Estado carregando={carregando} erro={erro} />
      {data && (
        <>
          <div className="mapa-grade">
            {data.itens.map((item) => {
              const pos = POSICAO[item.ufSigla]
              if (!pos) return null
              const f = faixa.get(item.idLocalidade)
              const ativo = item.idLocalidade === selecionado
              return (
                <button
                  key={item.idLocalidade}
                  type="button"
                  className={ativo ? 'quadrado ativo' : 'quadrado'}
                  style={{ gridColumn: pos[0] + 1, gridRow: pos[1] + 1, background: CORES[f], color: TEXTO[f] }}
                  title={`${item.nome}: ${formatar(item.valor)}`}
                  aria-label={`${item.nome}: ${formatar(item.valor)}`}
                  aria-pressed={ativo}
                  onClick={() => aoSelecionar(item.idLocalidade)}
                >
                  {item.ufSigla}
                </button>
              )
            })}
          </div>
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
            {data.indicador.fonte} · {data.ano}
          </p>
          <JsonBox dados={data} />
        </>
      )}
    </section>
  )
}
