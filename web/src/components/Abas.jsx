import { paletaDe } from '../paletas.js'

// Abas no topo do site: uma por assunto, cada uma com a cor do seu tema.
export default function Abas({ abas, ativa, aoSelecionar }) {
  return (
    <nav className="abas" role="tablist" aria-label="Assunto">
      {abas.map((a) => (
        <button
          key={a.id}
          type="button"
          role="tab"
          aria-selected={a.id === ativa}
          className={a.id === ativa ? 'aba ativa' : 'aba'}
          onClick={() => aoSelecionar(a.id)}
        >
          <span className="aba-cor" style={{ background: paletaDe(a.indicadores[0].codigo)[3] }} aria-hidden="true" />
          {a.nome}
        </button>
      ))}
    </nav>
  )
}
