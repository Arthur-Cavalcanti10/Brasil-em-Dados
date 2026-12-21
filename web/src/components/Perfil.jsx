import { perfil } from '../api.js'
import { formatarValor } from '../format.js'
import { useApi } from '../hooks/useApi.js'
import Estado from './Estado.jsx'
import JsonBox from './JsonBox.jsx'

export default function Perfil({ idLocalidade, indicadorAtivo }) {
  const { data, erro, carregando } = useApi(
    idLocalidade ? () => perfil(idLocalidade) : null,
    [idLocalidade],
  )

  return (
    <section className="cartao" aria-labelledby="titulo-perfil">
      <h2 id="titulo-perfil">Perfil da UF</h2>
      {!idLocalidade && <p className="aviso">Clique em um estado no mapa ou no ranking.</p>}
      <Estado carregando={carregando} erro={erro} />
      {data && (
        <>
          <p className="perfil-nome">
            {data.localidade.nome} <small>{data.localidade.ufSigla} · {data.localidade.regiao}</small>
          </p>
          {data.indicadores.length === 0 && <p className="aviso">Sem indicadores carregados para essa localidade.</p>}
          <div className="cartoes-valor">
            {data.indicadores.map((serie) => (
              <div
                className={serie.indicador.id === indicadorAtivo ? 'cartao-valor ativo' : 'cartao-valor'}
                key={serie.indicador.id}
              >
                <span className="rotulo">{serie.indicador.nome}</span>
                <ul>
                  {serie.pontos.map((ponto) => (
                    <li key={ponto.ano}>
                      <span>{ponto.ano}</span>
                      <strong>{formatarValor(ponto.valor, serie.indicador.unidade)}</strong>
                    </li>
                  ))}
                </ul>
                <span className="fonte">{serie.indicador.fonte}</span>
              </div>
            ))}
          </div>
          <JsonBox dados={data} />
        </>
      )}
    </section>
  )
}
