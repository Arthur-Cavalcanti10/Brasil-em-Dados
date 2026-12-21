import Estado from './Estado.jsx'
import JsonBox from './JsonBox.jsx'
import { paletaDe } from '../paletas.js'

const REGIOES = ['Norte', 'Nordeste', 'Sudeste', 'Sul', 'Centro-Oeste']

export default function Ranking({
  estado, modo, aoMudarModo, regiao, aoMudarRegiao, limite, aoMudarLimite, selecionado, aoSelecionar, formatar,
}) {
  const { data, erro, carregando } = estado
  const cor = paletaDe(data?.indicador.codigo)[3]
  const lista = data ? data[modo] : []
  const maior = Math.max(...lista.map((item) => Number(item.valor)), 1)

  return (
    <section className="cartao" aria-labelledby="titulo-ranking">
      <div className="cabecalho-cartao">
        <h2 id="titulo-ranking">
          Ranking{data && <small> · {data.indicador.nome}</small>}
        </h2>
        <div className="controles">
          <label>
            Região{' '}
            <select value={regiao} onChange={(e) => aoMudarRegiao(e.target.value)}>
              <option value="">Todas</option>
              {REGIOES.map((r) => (
                <option key={r} value={r}>{r}</option>
              ))}
            </select>
          </label>
          <label>
            Mostrar{' '}
            <select value={limite} onChange={(e) => aoMudarLimite(Number(e.target.value))}>
              <option value={5}>5</option>
              <option value={10}>10</option>
              <option value={27}>Todos (27)</option>
            </select>
          </label>
          <div className="segmentado" role="group" aria-label="Tipo de ranking">
            <button type="button" aria-pressed={modo === 'maiores'} onClick={() => aoMudarModo('maiores')}>
              Maiores
            </button>
            <button type="button" aria-pressed={modo === 'menores'} onClick={() => aoMudarModo('menores')}>
              Menores
            </button>
          </div>
        </div>
      </div>
      <Estado carregando={carregando} erro={erro} />
      {data && lista.length === 0 && <p className="aviso">Nenhum valor para esse filtro.</p>}
      {data && (
        <>
          <ol className="barras" key={`${data.indicador.id}-${modo}-${regiao}-${limite}`}>
            {lista.map((item, i) => (
              <li key={item.idLocalidade} style={{ '--i': i }}>
                <button
                  type="button"
                  className={item.idLocalidade === selecionado ? 'linha ativa' : 'linha'}
                  onClick={() => aoSelecionar(item.idLocalidade)}
                >
                  <span className="posicao">{item.posicao}</span>
                  <span className="nome">{item.nome}</span>
                  <span className="trilho">
                    <span className="barra" style={{ width: `${Math.max(2, (Number(item.valor) / maior) * 100)}%`, background: cor }} />
                  </span>
                  <span className="valor">{formatar(item.valor)}</span>
                </button>
              </li>
            ))}
          </ol>
          <p className="fonte">
            {data.indicador.fonte} · {data.ano}
          </p>
          <JsonBox dados={data} />
        </>
      )}
    </section>
  )
}
