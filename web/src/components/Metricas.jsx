import { paletaDe } from '../paletas.js'

// Seletor de indicador: um botao por metrica, com a cor da escala dela.
export default function Metricas({ indicadores, selecionado, aoSelecionar }) {
  return (
    <div className="metricas" role="group" aria-label="Indicador exibido no mapa e no ranking">
      {indicadores.map((i) => {
        const ativo = i.id === selecionado
        return (
          <button
            key={i.id}
            type="button"
            className={ativo ? 'metrica ativa' : 'metrica'}
            aria-pressed={ativo}
            onClick={() => aoSelecionar(i.id)}
          >
            <span className="amostra" style={{ background: paletaDe(i.codigo)[3] }} aria-hidden="true" />
            <span className="metrica-nome">{i.nome}</span>
            <span className="metrica-unidade">{i.unidade}</span>
          </button>
        )
      })}
    </div>
  )
}
