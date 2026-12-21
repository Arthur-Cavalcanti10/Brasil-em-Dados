import { useEffect, useState } from 'react'
import { API_URL, listarIndicadores, mapa as buscarMapa, ranking as buscarRanking } from './api.js'
import Estado from './components/Estado.jsx'
import Mapa from './components/Mapa.jsx'
import Metricas from './components/Metricas.jsx'
import Perfil from './components/Perfil.jsx'
import Ranking from './components/Ranking.jsx'
import { formatarValor } from './format.js'
import { useApi } from './hooks/useApi.js'

export default function App() {
  const [indicadorId, setIndicadorId] = useState(null)
  const [regiao, setRegiao] = useState('')
  const [modo, setModo] = useState('maiores')
  const [limite, setLimite] = useState(10)
  const [selecionado, setSelecionado] = useState(null)

  const indicadores = useApi(() => listarIndicadores(), [])

  // Quando a lista chega, escolhe o primeiro indicador.
  useEffect(() => {
    if (indicadores.data?.length && indicadorId === null) setIndicadorId(indicadores.data[0].id)
  }, [indicadores.data, indicadorId])

  const indicador = indicadores.data?.find((i) => i.id === indicadorId)
  const formatar = (valor) => formatarValor(valor, indicador?.unidade)

  const mapa = useApi(indicadorId ? () => buscarMapa(indicadorId) : null, [indicadorId])
  const ranking = useApi(
    indicadorId ? () => buscarRanking(indicadorId, { regiao, limite }) : null,
    [indicadorId, regiao, limite],
  )

  return (
    <>
      <header className="topo">
        <div>
          <h1>Brasil em Dados</h1>
          <p>Dados do IBGE por estado · API: {API_URL}</p>
        </div>
      </header>

      <main className="pagina">
        <Estado carregando={indicadores.carregando} erro={indicadores.erro} />
        {indicadores.data?.length === 0 && (
          <p className="aviso">A API respondeu, mas não há indicadores no banco. Rode o ETL.</p>
        )}
        {indicador && (
          <>
            <Metricas indicadores={indicadores.data} selecionado={indicadorId} aoSelecionar={setIndicadorId} />
            <div className="grade">
              <Mapa estado={mapa} selecionado={selecionado} aoSelecionar={setSelecionado} formatar={formatar} />
              <Ranking
                estado={ranking}
                modo={modo}
                aoMudarModo={setModo}
                regiao={regiao}
                aoMudarRegiao={setRegiao}
                limite={limite}
                aoMudarLimite={setLimite}
                selecionado={selecionado}
                aoSelecionar={setSelecionado}
                formatar={formatar}
              />
            </div>
            <Perfil idLocalidade={selecionado} indicadorAtivo={indicadorId} />
          </>
        )}
      </main>
    </>
  )
}
