// Mostra "Carregando..." ou a mensagem de erro; nao renderiza nada quando esta tudo certo.
export default function Estado({ carregando, erro }) {
  if (erro) {
    return (
      <p className="aviso erro" role="alert">
        {erro.message}
      </p>
    )
  }
  if (carregando) return <p className="aviso">Carregando...</p>
  return null
}
