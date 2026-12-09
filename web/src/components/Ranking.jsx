import Estado from './Estado.jsx'
import JsonBox from './JsonBox.jsx'

const REGIOES = ['Norte', 'Nordeste', 'Sudeste', 'Sul', 'Centro-Oeste']

export default function Ranking({
  estado, modo, aoMudarModo, regiao, aoMudarRegiao, selecionado, aoSelecionar, formatar,
}) {
  const { data, erro, carregando } = estado
  const lista = data ? data[modo] : []
  const maior = Math.max(...lista.map((item) => Number(item.valor)), 1)

  return (
    <section className="cartao" aria-labelledby="titulo-ranking">
      <div className="cabecalho-cartao">
        <h2 id="titulo-ranking">Ranking</h2>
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
          <ol className="barras">
            {lista.map((item) => (
              <li key={item.idLocalidade}>
                <button
                  type="button"
                  className={item.idLocalidade === selecionado ? 'linha ativa' : 'linha'}
                  onClick={() => aoSelecionar(item.idLocalidade)}
                >
                  <span className="posicao">{item.posicao}</span>
                  <span className="nome">{item.nome}</span>
                  <span className="trilho">
                    <span className="barra" style={{ width: `${Math.max(2, (Number(item.valor) / maior) * 100)}%` }} />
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
