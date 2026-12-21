// Abas no topo do site: uma por assunto (população, educação, saúde...).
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
          {a.nome}
        </button>
      ))}
    </nav>
  )
}
