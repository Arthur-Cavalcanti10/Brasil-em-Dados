import { useEffect, useState } from 'react'
import { API_URL, listarIndicadores, mapa as buscarMapa, ranking as buscarRanking } from './api.js'
import Abas from './components/Abas.jsx'
import Estado from './components/Estado.jsx'
import Mapa from './components/Mapa.jsx'
import Metricas from './components/Metricas.jsx'
import PainelEstado from './components/PainelEstado.jsx'
import Ranking from './components/Ranking.jsx'
import { formatarValor } from './format.js'
import { useApi } from './hooks/useApi.js'
import { paletaDe } from './paletas.js'
import { abasDisponiveis } from './temas.js'

export default function App() {
  const [indicadorId, setIndicadorId] = useState(null)
  const [abaId, setAbaId] = useState(null)
  const [regiao, setRegiao] = useState('')
  const [modo, setModo] = useState('maiores')
  const [limite, setLimite] = useState(10)
  const [selecionado, setSelecionado] = useState(null)

  const indicadores = useApi(() => listarIndicadores(), [])

  const abas = abasDisponiveis(indicadores.data ?? [])
  const aba = abas.find((a) => a.id === abaId) ?? abas[0]

  // Troca de aba: seleciona o primeiro indicador dela.
  const escolherAba = (id) => {
    setAbaId(id)
    setIndicadorId(abas.find((a) => a.id === id).indicadores[0].id)
  }

  // Quando a lista chega, abre a primeira aba.
  useEffect(() => {
    if (aba && indicadorId === null) setIndicadorId(aba.indicadores[0].id)
  }, [aba, indicadorId])

  const indicador = indicadores.data?.find((i) => i.id === indicadorId)
  const formatar = (valor) => formatarValor(valor, indicador?.unidade)
  const paleta = paletaDe(indicador?.codigo)

  // Os 9 mapas alimentam os numeros do Brasil inteiro mostrados ao lado do mapa.
  const mapasBrasil = useApi(
    indicadores.data?.length ? () => Promise.all(indicadores.data.map((i) => buscarMapa(i.id))) : null,
    [indicadores.data],
  )
  const mapa = useApi(indicadorId ? () => buscarMapa(indicadorId) : null, [indicadorId])
  const ranking = useApi(
    indicadorId ? () => buscarRanking(indicadorId, { regiao, limite }) : null,
    [indicadorId, regiao, limite],
  )

  return (
    <div className="app" style={{ '--tema': paleta[3], '--tema-escuro': paleta[4], '--tema-claro': paleta[0], '--tema-medio': paleta[1] }}>
      <header className="topo">
        <div className="topo-interno">
          <div className="marca">
            <h1>Brasil em Dados</h1>
            <p>Indicadores do IBGE nos 27 estados</p>
          </div>
          {abas.length > 0 && <Abas abas={abas} ativa={aba.id} aoSelecionar={escolherAba} />}
        </div>
        <span className="fio-tema" aria-hidden="true" />
      </header>

      <main className="pagina">
        <Estado carregando={indicadores.carregando} erro={indicadores.erro} />
        {indicadores.data?.length === 0 && (
          <p className="aviso">A API respondeu, mas não há indicadores no banco. Rode o ETL.</p>
        )}
        {indicador && (
          <>
            <div className="destaque">
              <div className="destaque-texto" key={indicador.id}>
                <h2>{indicador.nome}</h2>
                <p>
                  {indicador.unidade} · {indicador.fonte}
                </p>
              </div>
              <Metricas indicadores={aba.indicadores} selecionado={indicadorId} aoSelecionar={setIndicadorId} />
            </div>
            <div className={selecionado ? 'grade detalhe' : 'grade'}>
              <Mapa
                estado={mapa}
                selecionado={selecionado}
                aoSelecionar={setSelecionado}
                aoVoltar={() => setSelecionado(null)}
                formatar={formatar}
              />
              <PainelEstado selecionado={selecionado} indicadorAtivo={indicadorId} mapasBrasil={mapasBrasil.data} />
            </div>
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
          </>
        )}
      </main>
      <footer className="rodape">
        <span>Fonte dos dados: IBGE · API em {API_URL}</span>
        <span>Mapa: @svg-maps/brazil (CC BY 4.0)</span>
      </footer>
    </div>
  )
}
