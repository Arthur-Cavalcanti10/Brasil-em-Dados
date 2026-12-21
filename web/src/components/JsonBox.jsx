// Mostra a resposta crua da API: util para conferir o formato dos dados enquanto testamos.
export default function JsonBox({ dados }) {
  if (!dados) return null
  return (
    <details className="json">
      <summary>Ver JSON da resposta</summary>
      <pre>{JSON.stringify(dados, null, 2)}</pre>
    </details>
  )
}
